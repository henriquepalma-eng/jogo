package com.mycompany.mavenproject1.controller;

import com.mycompany.mavenproject1.App;
import com.mycompany.mavenproject1.dao.PartidaDAO;
import com.mycompany.mavenproject1.model.Cliente;
import com.mycompany.mavenproject1.model.Jogador;
import com.mycompany.mavenproject1.model.Partida;
import com.mycompany.mavenproject1.model.Pedido;
import com.mycompany.mavenproject1.util.AchievementService;
import com.mycompany.mavenproject1.util.GameContext;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.sql.Timestamp;
import java.util.*;

/**
 * Controller da Tela de Gameplay com Efeitos Visuais e Micro-Animações.
 * Atende aos requisitos da Seção 4.2 e Seção 11 (Bônus de Animações).
 */
public class GameplayController implements Initializable {

    @FXML private Label lblTempo;
    @FXML private Label lblPontuacao;
    @FXML private Label lblMoedasRun;
    @FXML private Label lblClientesAtendidos;
    @FXML private Label lblMensagemStatus;

    // Clientes no Balcão
    @FXML private VBox boxCliente1;
    @FXML private Label lblNomeCliente1;
    @FXML private Label lblPratoCliente1;
    @FXML private Label lblIngredientesCliente1;
    @FXML private ProgressBar barPaciencia1;
    @FXML private Button btnAtenderCliente1;

    @FXML private VBox boxCliente2;
    @FXML private Label lblNomeCliente2;
    @FXML private Label lblPratoCliente2;
    @FXML private Label lblIngredientesCliente2;
    @FXML private ProgressBar barPaciencia2;
    @FXML private Button btnAtenderCliente2;

    @FXML private VBox boxCliente3;
    @FXML private Label lblNomeCliente3;
    @FXML private Label lblPratoCliente3;
    @FXML private Label lblIngredientesCliente3;
    @FXML private ProgressBar barPaciencia3;
    @FXML private Button btnAtenderCliente3;

    // Bancada de Montagem
    @FXML private ListView<String> listPratoMontado;
    @FXML private Button btnLimparPrato;

    // Painel de Fim de Run
    @FXML private VBox painelFimRun;
    @FXML private Label lblResumoTitulo;
    @FXML private Label lblResumoPontos;
    @FXML private Label lblResumoMoedas;
    @FXML private Label lblResumoClientes;

    private final GameContext context = GameContext.getInstance();
    private final PartidaDAO partidaDAO = new PartidaDAO();

    private Timeline gameLoop;
    private int tempoRestanteSegundos = 60;
    private int pontuacaoTotal = 0;
    private int moedasGanhasRun = 0;
    private int clientesAtendidosCount = 0;

    private final List<String> pratoAtual = new ArrayList<>();
    private final Cliente[] slotsClientes = new Cliente[3];
    private final Random random = new Random();

    // Upgrades calculados
    private double bonusVelocidade = 1.0;
    private double bonusPaciencia = 1.0;
    private double bonusGorjeta = 1.0;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        carregarEfeitosUpgrades();
        iniciarNovaRun();
    }

    private void carregarEfeitosUpgrades() {
        int nivelFogao = context.getNivelUpgrade("fogao_rapido");
        int nivelPaciencia = context.getNivelUpgrade("paciencia_cliente");
        int nivelGorjeta = context.getNivelUpgrade("gorjeta_extra");

        bonusVelocidade = 1.0 + (nivelFogao * 0.15);
        bonusPaciencia = 1.0 + (nivelPaciencia * 0.20);
        bonusGorjeta = 1.0 + (nivelGorjeta * 0.25);
    }

    private void iniciarNovaRun() {
        tempoRestanteSegundos = 60;
        pontuacaoTotal = 0;
        moedasGanhasRun = 0;
        clientesAtendidosCount = 0;
        pratoAtual.clear();
        listPratoMontado.getItems().clear();
        painelFimRun.setVisible(false);
        lblMensagemStatus.setText("Prepare os pedidos antes que a paciência do cliente acabe!");

        // Inicializar clientes nos slots
        for (int i = 0; i < 3; i++) {
            gerarNovoCliente(i);
        }
        atualizarVisualClientes();

        // Iniciar Loop do Jogo (1 atualização a cada 0.5s)
        if (gameLoop != null) gameLoop.stop();
        gameLoop = new Timeline(new KeyFrame(Duration.millis(500), e -> atualizarTick()));
        gameLoop.setCycleCount(Timeline.INDEFINITE);
        gameLoop.play();
    }

    private void atualizarTick() {
        // Decrementa paciência dos clientes
        double delta = 0.5;
        for (int i = 0; i < 3; i++) {
            Cliente c = slotsClientes[i];
            if (c != null && !c.isAtendido() && !c.isDesistiu()) {
                c.decrementarPaciencia(delta);
                if (c.isDesistiu()) {
                    lblMensagemStatus.setText("Um cliente cansou de esperar e foi embora!");
                    gerarNovoCliente(i);
                }
            }
        }

        // Atualiza timer da run a cada 2 ticks (1 segundo)
        if (System.currentTimeMillis() % 1000 < 550) {
            tempoRestanteSegundos--;
            lblTempo.setText(tempoRestanteSegundos + "s");
            
            // Efeito visual no timer nos últimos 10 segundos
            if (tempoRestanteSegundos <= 10) {
                lblTempo.setStyle("-fx-text-fill: #ff3838; -fx-font-size: 24px; -fx-font-weight: bold;");
            } else {
                lblTempo.setStyle("-fx-text-fill: #ff4757; -fx-font-size: 20px; -fx-font-weight: bold;");
            }

            if (tempoRestanteSegundos <= 0) {
                finalizarRun();
            }
        }

        atualizarVisualClientes();
        atualizarPlacar();
    }

    private void gerarNovoCliente(int slot) {
        List<Pedido> cardapio = criarCardapio();
        Pedido pedidoEscolhido = cardapio.get(random.nextInt(cardapio.size()));

        String[] nomes = {"Cliente Apressado", "Estudante Faminto", "Gourmet Exigente", "Turista Curioso", "Trabalhador no Almoço"};
        String nome = nomes[random.nextInt(nomes.length)];

        double pacienciaBase = pedidoEscolhido.getTempoMaximo() * bonusPaciencia;
        slotsClientes[slot] = new Cliente(nome, "🧑‍🍳", pedidoEscolhido, pacienciaBase);
    }

    private List<Pedido> criarCardapio() {
        List<Pedido> lista = new ArrayList<>();
        lista.add(new Pedido("Hambúrguer Simples", Arrays.asList("Pão", "Hambúrguer", "Alface"), 20, 50, 18));
        lista.add(new Pedido("Cheeseburger Completo", Arrays.asList("Pão", "Hambúrguer", "Queijo", "Tomate"), 30, 80, 20));
        lista.add(new Pedido("Combo Duplo", Arrays.asList("Pão", "Hambúrguer", "Queijo", "Batata Frita"), 40, 100, 22));
        lista.add(new Pedido("Super Lanche Mestre", Arrays.asList("Pão", "Hambúrguer", "Queijo", "Alface", "Tomate", "Molho"), 55, 150, 25));
        lista.add(new Pedido("Batata & Refrigerante", Arrays.asList("Batata Frita", "Refrigerante"), 18, 40, 15));
        return lista;
    }

    private void atualizarVisualClientes() {
        atualizarSlotVisual(boxCliente1, lblNomeCliente1, lblPratoCliente1, lblIngredientesCliente1, barPaciencia1, slotsClientes[0]);
        atualizarSlotVisual(boxCliente2, lblNomeCliente2, lblPratoCliente2, lblIngredientesCliente2, barPaciencia2, slotsClientes[1]);
        atualizarSlotVisual(boxCliente3, lblNomeCliente3, lblPratoCliente3, lblIngredientesCliente3, barPaciencia3, slotsClientes[2]);
    }

    private void atualizarSlotVisual(VBox box, Label lblNome, Label lblPrato, Label lblIngredientes, ProgressBar bar, Cliente c) {
        if (c != null) {
            box.setDisable(false);
            lblNome.setText(c.getNome());
            lblPrato.setText(c.getPedido().getNomePrato());
            lblIngredientes.setText(String.join(" + ", c.getPedido().getIngredientes()));
            double progresso = c.getProgressoPaciencia();
            bar.setProgress(progresso);

            if (progresso > 0.6) {
                bar.setStyle("-fx-accent: #2ecc71;"); // Verde
                box.setStyle("-fx-border-color: #747d8c; -fx-border-width: 1.5px;");
            } else if (progresso > 0.25) {
                bar.setStyle("-fx-accent: #f39c12;"); // Laranja
                box.setStyle("-fx-border-color: #f39c12; -fx-border-width: 1.5px;");
            } else {
                // Alerta Crítico Piscante!
                boolean tickPiscar = (System.currentTimeMillis() / 250) % 2 == 0;
                bar.setStyle(tickPiscar ? "-fx-accent: #ff3838;" : "-fx-accent: #5e0b0b;");
                box.setStyle("-fx-border-color: " + (tickPiscar ? "#ff3838;" : "#5e0b0b;") + " -fx-border-width: 2.5px;");
                lblPrato.setText("⚠️ " + c.getPedido().getNomePrato());
            }
        }
    }

    private void atualizarPlacar() {
        lblPontuacao.setText(String.valueOf(pontuacaoTotal));
        lblMoedasRun.setText(String.valueOf(moedasGanhasRun));
        lblClientesAtendidos.setText(String.valueOf(clientesAtendidosCount));
    }

    @FXML
    private void adicionarIngrediente(javafx.event.ActionEvent event) {
        if (event.getSource() instanceof Button) {
            Button btn = (Button) event.getSource();
            animarCliqueBotao(btn);
            String ingrediente = btn.getText();
            pratoAtual.add(ingrediente);
            listPratoMontado.getItems().add("➕ " + ingrediente);
        }
    }

    @FXML
    private void limparPrato() {
        if (btnLimparPrato != null) {
            animarCliqueBotao(btnLimparPrato);
        }
        pratoAtual.clear();
        listPratoMontado.getItems().clear();
        lblMensagemStatus.setText("Prato limpo! Monte os ingredientes da receita.");
    }

    @FXML
    private void tentarEntregarSlot1() { entregarPedido(0); }
    @FXML
    private void tentarEntregarSlot2() { entregarPedido(1); }
    @FXML
    private void tentarEntregarSlot3() { entregarPedido(2); }

    private void entregarPedido(int slot) {
        Cliente c = slotsClientes[slot];
        if (c == null) return;

        VBox boxSlot = (slot == 0) ? boxCliente1 : (slot == 1) ? boxCliente2 : boxCliente3;

        if (c.getPedido().verificarReceita(pratoAtual)) {
            // Sucesso!
            int moedas = (int) (c.getPedido().getRecompensaMoedas() * bonusGorjeta);
            int pontos = (int) (c.getPedido().getRecompensaPontos() * bonusVelocidade);

            moedasGanhasRun += moedas;
            pontuacaoTotal += pontos;
            clientesAtendidosCount++;

            // Animação de pontuação flutuante
            animarPontuacaoFlutuante(boxSlot, moedas, pontos);

            // Verificação de Conquistas (Achievements)
            AchievementService.verificarPrimeiroPrato(boxSlot);
            AchievementService.verificarAtendimentos(clientesAtendidosCount, boxSlot);

            lblMensagemStatus.setText("✅ Sucesso! Pedido de " + c.getNome() + " entregue com perfeição! (+" + moedas + " Moedas)");
            limparPrato();
            gerarNovoCliente(slot);
            atualizarPlacar();
        } else {
            // Tremor de erro visual na caixa do cliente
            aplicarTremorErro(boxSlot);
            lblMensagemStatus.setText("❌ Ops! A receita que você montou não combina com o pedido desse cliente!");
        }
    }

    // ==========================================
    // SISTEMA DE ANIMAÇÕES VISUAIS (GAME JUICE)
    // ==========================================

    private void animarCliqueBotao(Button btn) {
        ScaleTransition st = new ScaleTransition(Duration.millis(80), btn);
        st.setToX(0.90);
        st.setToY(0.90);
        st.setAutoReverse(true);
        st.setCycleCount(2);
        st.play();
    }

    private void aplicarTremorErro(Node node) {
        TranslateTransition t1 = new TranslateTransition(Duration.millis(40), node);
        t1.setByX(-10);
        TranslateTransition t2 = new TranslateTransition(Duration.millis(40), node);
        t2.setByX(20);
        TranslateTransition t3 = new TranslateTransition(Duration.millis(40), node);
        t3.setByX(-20);
        TranslateTransition t4 = new TranslateTransition(Duration.millis(40), node);
        t4.setByX(10);
        SequentialTransition seq = new SequentialTransition(t1, t2, t3, t4);
        seq.play();

        String estiloOriginal = node.getStyle();
        node.setStyle(estiloOriginal + "; -fx-border-color: #ff3838; -fx-border-width: 2.5px;");
        Timeline flash = new Timeline(new KeyFrame(Duration.millis(350), e -> node.setStyle(estiloOriginal)));
        flash.play();
    }

    private void animarPontuacaoFlutuante(VBox container, int moedas, int pontos) {
        Label popup = new Label("+" + moedas + " 💰 (+" + pontos + " ⭐)");
        popup.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #ffd32a; -fx-effect: dropshadow(one-pass-box, black, 6, 0, 0, 2);");
        container.getChildren().add(popup);

        TranslateTransition tt = new TranslateTransition(Duration.millis(850), popup);
        tt.setByY(-35);

        FadeTransition ft = new FadeTransition(Duration.millis(850), popup);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);

        ScaleTransition st = new ScaleTransition(Duration.millis(300), popup);
        st.setFromX(0.7);
        st.setFromY(0.7);
        st.setToX(1.15);
        st.setToY(1.15);

        ParallelTransition pt = new ParallelTransition(tt, ft, st);
        pt.setOnFinished(e -> container.getChildren().remove(popup));
        pt.play();
    }

    private void finalizarRun() {
        if (gameLoop != null) gameLoop.stop();

        Jogador jogador = context.getJogadorLogado();
        if (jogador != null) {
            jogador.adicionarMoedas(moedasGanhasRun);
            jogador.adicionarReputacao(pontuacaoTotal / 10);
            context.salvarProgressoJogador();

            // Salvar no banco PostgreSQL
            Partida partida = new Partida(0, jogador.getId(), jogador.getNome(), pontuacaoTotal, clientesAtendidosCount, moedasGanhasRun, false, new Timestamp(System.currentTimeMillis()));
            partidaDAO.salvar(partida);
        }

        // Exibir painel de resultados com animação de fade in
        lblResumoTitulo.setText("FIM DO TURNO DE TRABALHO!");
        lblResumoPontos.setText("Pontuação: " + pontuacaoTotal);
        lblResumoMoedas.setText("Moedas Ganhas: +" + moedasGanhasRun);
        lblResumoClientes.setText("Clientes Atendidos: " + clientesAtendidosCount);
        painelFimRun.setOpacity(0.0);
        painelFimRun.setVisible(true);

        FadeTransition ftModal = new FadeTransition(Duration.millis(400), painelFimRun);
        ftModal.setFromValue(0.0);
        ftModal.setToValue(1.0);
        ftModal.play();
    }

    @FXML
    private void jogarNovamente() {
        iniciarNovaRun();
    }

    @FXML
    private void irParaUpgrades() throws IOException {
        if (gameLoop != null) gameLoop.stop();
        App.setRoot("upgrades");
    }

    @FXML
    private void voltarAoMenu() throws IOException {
        if (gameLoop != null) gameLoop.stop();
        App.setRoot("menu");
    }

    @FXML
    private void abrirInventario() {
        App.abrirInventario();
    }
}

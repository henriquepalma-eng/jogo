package com.mycompany.mavenproject1.controller;

import com.mycompany.mavenproject1.App;
import com.mycompany.mavenproject1.dao.ItemDAO;
import com.mycompany.mavenproject1.dao.PartidaDAO;
import com.mycompany.mavenproject1.model.Cliente;
import com.mycompany.mavenproject1.model.Item;
import com.mycompany.mavenproject1.model.Jogador;
import com.mycompany.mavenproject1.model.Partida;
import com.mycompany.mavenproject1.model.Pedido;
import com.mycompany.mavenproject1.util.AchievementService;
import com.mycompany.mavenproject1.util.GameContext;
import com.mycompany.mavenproject1.util.SoundManager;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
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

    @FXML private StackPane rootPane;
    @FXML private Label lblTempo;
    @FXML private Label lblPontuacao;
    @FXML private Label lblMoedasRun;
    @FXML private Label lblClientesAtendidos;
    @FXML private Label lblMensagemStatus;
    @FXML private Label lblCombo;
    @FXML private Label lblBuffAtivo;
    @FXML private Label lblRushHour;
    @FXML private Button btnSom;

    // Clientes no Balcão
    @FXML private VBox boxCliente1;
    @FXML private ImageView imgCliente1;
    @FXML private Label lblNomeCliente1;
    @FXML private Label lblPratoCliente1;
    @FXML private Label lblIngredientesCliente1;
    @FXML private ProgressBar barPaciencia1;
    @FXML private Button btnAtenderCliente1;

    @FXML private VBox boxCliente2;
    @FXML private ImageView imgCliente2;
    @FXML private Label lblNomeCliente2;
    @FXML private Label lblPratoCliente2;
    @FXML private Label lblIngredientesCliente2;
    @FXML private ProgressBar barPaciencia2;
    @FXML private Button btnAtenderCliente2;

    @FXML private VBox boxCliente3;
    @FXML private ImageView imgCliente3;
    @FXML private Label lblNomeCliente3;
    @FXML private Label lblPratoCliente3;
    @FXML private Label lblIngredientesCliente3;
    @FXML private ProgressBar barPaciencia3;
    @FXML private Button btnAtenderCliente3;

    // Bancada de Montagem
    @FXML private ListView<String> listPratoMontado;
    @FXML private Button btnLimparPrato;
    @FXML private Button btnIng1, btnIng2, btnIng3, btnIng4, btnIng5, btnIng6, btnIng7, btnIng8;

    // Consumíveis Rápidos
    @FXML private Button btnUsarCafe, btnUsarSobremesa, btnUsarTempero;
    @FXML private Label lblBtnCafe, lblBtnSobremesa, lblBtnTempero;

    // Painel de Fim de Run
    @FXML private VBox painelFimRun;
    @FXML private VBox boxLevelUp;
    @FXML private Label lblLevelUpTitulo;
    @FXML private Label lblLevelUpSubtitulo;
    @FXML private Label lblResumoTitulo;
    @FXML private Label lblResumoPontos;
    @FXML private Label lblResumoMoedas;
    @FXML private Label lblResumoClientes;

    private final GameContext context = GameContext.getInstance();
    private final PartidaDAO partidaDAO = new PartidaDAO();
    private final ItemDAO itemDAO = new ItemDAO();

    private Timeline gameLoop;
    private int tempoRestanteSegundos = 60;
    private int pontuacaoTotal = 0;
    private int moedasGanhasRun = 0;
    private int clientesAtendidosCount = 0;
    private int comboAtual = 0;

    // Buffs de Consumíveis na Run
    private int cafeSegundosRestantes = 0;
    private boolean temperoDouradoAtivo = false;
    private int qtdCafe = 0, qtdSobremesa = 0, qtdTempero = 0;
    private int idCafe = 0, idSobremesa = 0, idTempero = 0;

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
        configurarAtalhosTeclado();
        desativarFocoBotoes();
        atualizarBotaoSom();
        iniciarNovaRun();
    }

    private void desativarFocoBotoes() {
        Button[] botoes = {btnIng1, btnIng2, btnIng3, btnIng4, btnIng5, btnIng6, btnIng7, btnIng8,
                btnAtenderCliente1, btnAtenderCliente2, btnAtenderCliente3, btnLimparPrato,
                btnUsarCafe, btnUsarSobremesa, btnUsarTempero, btnSom};
        for (Button b : botoes) {
            if (b != null) b.setFocusTraversable(false);
        }
        if (listPratoMontado != null) listPratoMontado.setFocusTraversable(false);
    }

    private void configurarAtalhosTeclado() {
        if (rootPane == null) return;
        final javafx.event.EventHandler<KeyEvent> keyFilter = this::tratarTeclaPressionada;
        rootPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (oldScene != null) {
                oldScene.removeEventFilter(KeyEvent.KEY_PRESSED, keyFilter);
            }
            if (newScene != null) {
                newScene.addEventFilter(KeyEvent.KEY_PRESSED, keyFilter);
            }
        });
    }

    private void tratarTeclaPressionada(KeyEvent event) {
        if (painelFimRun != null && painelFimRun.isVisible()) {
            return;
        }
        KeyCode code = event.getCode();
        Button btnIngrediente = null;

        switch (code) {
            case DIGIT1: case NUMPAD1: btnIngrediente = btnIng1; break;
            case DIGIT2: case NUMPAD2: btnIngrediente = btnIng2; break;
            case DIGIT3: case NUMPAD3: btnIngrediente = btnIng3; break;
            case DIGIT4: case NUMPAD4: btnIngrediente = btnIng4; break;
            case DIGIT5: case NUMPAD5: btnIngrediente = btnIng5; break;
            case DIGIT6: case NUMPAD6: btnIngrediente = btnIng6; break;
            case DIGIT7: case NUMPAD7: btnIngrediente = btnIng7; break;
            case DIGIT8: case NUMPAD8: btnIngrediente = btnIng8; break;
            case Q:
                if (btnAtenderCliente1 != null) animarCliqueBotao(btnAtenderCliente1);
                entregarPedido(0);
                event.consume();
                return;
            case W:
                if (btnAtenderCliente2 != null) animarCliqueBotao(btnAtenderCliente2);
                entregarPedido(1);
                event.consume();
                return;
            case E:
                if (btnAtenderCliente3 != null) animarCliqueBotao(btnAtenderCliente3);
                entregarPedido(2);
                event.consume();
                return;
            case SPACE: case DELETE: case BACK_SPACE:
                limparPrato();
                event.consume();
                return;
            case Z:
                usarCafe();
                event.consume();
                return;
            case X:
                usarSobremesa();
                event.consume();
                return;
            case C:
                usarTempero();
                event.consume();
                return;
            default:
                return;
        }

        if (btnIngrediente != null) {
            adicionarIngredientePorBotao(btnIngrediente);
            event.consume();
        }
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
        comboAtual = 0;
        cafeSegundosRestantes = 0;
        temperoDouradoAtivo = false;
        pratoAtual.clear();
        listPratoMontado.getItems().clear();
        painelFimRun.setVisible(false);
        lblMensagemStatus.setText("Prepare os pedidos antes que a paciência do cliente acabe!");

        carregarConsumiveis();
        atualizarIndicadoresDinamicos();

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

    private void carregarConsumiveis() {
        qtdCafe = 0;
        qtdSobremesa = 0;
        qtdTempero = 0;
        Jogador j = context.getJogadorLogado();
        if (j != null) {
            List<Item> itens = itemDAO.listarInventarioJogador(j.getId());
            for (Item item : itens) {
                if ("cafe_espresso".equals(item.getChave())) {
                    idCafe = item.getId();
                    qtdCafe = item.getQuantidade();
                } else if ("sobremesa_cortesia".equals(item.getChave())) {
                    idSobremesa = item.getId();
                    qtdSobremesa = item.getQuantidade();
                } else if ("tempero_dourado".equals(item.getChave())) {
                    idTempero = item.getId();
                    qtdTempero = item.getQuantidade();
                }
            }
        }
        atualizarBotoesConsumiveis();
    }

    private void atualizarBotoesConsumiveis() {
        if (lblBtnCafe != null) lblBtnCafe.setText("☕ Café 2x Pts (" + qtdCafe + ")");
        if (btnUsarCafe != null) btnUsarCafe.setDisable(qtdCafe <= 0);

        if (lblBtnSobremesa != null) lblBtnSobremesa.setText("🍰 +50% Paciência (" + qtdSobremesa + ")");
        if (btnUsarSobremesa != null) btnUsarSobremesa.setDisable(qtdSobremesa <= 0);

        if (lblBtnTempero != null) lblBtnTempero.setText("🧂 2x Moedas (" + qtdTempero + ")");
        if (btnUsarTempero != null) btnUsarTempero.setDisable(qtdTempero <= 0);
    }

    private void atualizarTick() {
        // Decrementa paciência dos clientes (50% mais lento com Café Expresso Turbo ativo)
        double delta = (cafeSegundosRestantes > 0) ? 0.25 : 0.5;
        for (int i = 0; i < 3; i++) {
            Cliente c = slotsClientes[i];
            if (c != null && !c.isAtendido() && !c.isDesistiu()) {
                c.decrementarPaciencia(delta);
                if (c.isDesistiu()) {
                    SoundManager.playClienteSaiu();
                    comboAtual = 0;
                    lblMensagemStatus.setText("Um cliente cansou de esperar e foi embora! Combo zerado!");
                    gerarNovoCliente(i);
                }
            }
        }

        // Atualiza timer da run a cada 2 ticks (1 segundo)
        if (System.currentTimeMillis() % 1000 < 550) {
            tempoRestanteSegundos--;
            if (cafeSegundosRestantes > 0) {
                cafeSegundosRestantes--;
            }
            lblTempo.setText(tempoRestanteSegundos + "s");

            // Efeito visual no timer nos últimos 10 segundos
            if (tempoRestanteSegundos <= 10 && tempoRestanteSegundos > 0) {
                lblTempo.setStyle("-fx-text-fill: #ff3838; -fx-font-size: 24px; -fx-font-weight: bold;");
                SoundManager.playTicTac();
            } else {
                lblTempo.setStyle("-fx-text-fill: #ff4757; -fx-font-size: 20px; -fx-font-weight: bold;");
            }

            if (tempoRestanteSegundos <= 0) {
                finalizarRun();
            }
        }

        atualizarIndicadoresDinamicos();
        atualizarVisualClientes();
        atualizarPlacar();
    }

    private static final String[][] TIPOS_CLIENTES = {
        {"Cliente Apressado", "cliente_apressado.png"},
        {"Estudante Faminto", "cliente_estudante.png"},
        {"Gourmet Exigente", "cliente_gourmet.png"},
        {"Turista Curioso", "cliente_turista.png"},
        {"Trabalhador no Almoço", "cliente_trabalhador.png"},
        {"Influencer Gastronômico", "cliente_influencer.png"},
        {"Vovó Simpática", "cliente_vovo.png"}
    };
    private final Map<String, Image> cacheImagensClientes = new HashMap<>();

    private void gerarNovoCliente(int slot) {
        List<Pedido> cardapio = criarCardapio();
        Pedido pedidoEscolhido = cardapio.get(random.nextInt(cardapio.size()));

        String[] tipo = TIPOS_CLIENTES[random.nextInt(TIPOS_CLIENTES.length)];
        String nome = tipo[0];
        String sprite = tipo[1];

        double pacienciaBase = pedidoEscolhido.getTempoMaximo() * bonusPaciencia;
        slotsClientes[slot] = new Cliente(nome, sprite, pedidoEscolhido, pacienciaBase);
    }

    private Image obterImagemCliente(String nomeArquivo) {
        return cacheImagensClientes.computeIfAbsent(nomeArquivo, arquivo -> {
            URL url = getClass().getResource("/com/mycompany/mavenproject1/assets/" + arquivo);
            return url != null ? new Image(url.toExternalForm()) : null;
        });
    }

    private List<Pedido> criarCardapio() {
        List<Pedido> lista = new ArrayList<>();
        lista.add(new Pedido("Hambúrguer Simples", Arrays.asList("Pão", "Hambúrguer", "Alface"), 10, 40, 18));
        lista.add(new Pedido("Cheeseburger Completo", Arrays.asList("Pão", "Hambúrguer", "Queijo", "Tomate"), 14, 60, 20));
        lista.add(new Pedido("Combo Duplo", Arrays.asList("Pão", "Hambúrguer", "Queijo", "Batata Frita"), 18, 80, 22));
        lista.add(new Pedido("Super Lanche Mestre", Arrays.asList("Pão", "Hambúrguer", "Queijo", "Alface", "Tomate", "Molho"), 24, 110, 25));
        lista.add(new Pedido("Batata & Refrigerante", Arrays.asList("Batata Frita", "Refrigerante"), 8, 30, 15));
        return lista;
    }

    private void atualizarVisualClientes() {
        atualizarSlotVisual(boxCliente1, imgCliente1, lblNomeCliente1, lblPratoCliente1, lblIngredientesCliente1, barPaciencia1, slotsClientes[0]);
        atualizarSlotVisual(boxCliente2, imgCliente2, lblNomeCliente2, lblPratoCliente2, lblIngredientesCliente2, barPaciencia2, slotsClientes[1]);
        atualizarSlotVisual(boxCliente3, imgCliente3, lblNomeCliente3, lblPratoCliente3, lblIngredientesCliente3, barPaciencia3, slotsClientes[2]);
    }

    private void atualizarSlotVisual(VBox box, ImageView imgCliente, Label lblNome, Label lblPrato, Label lblIngredientes, ProgressBar bar, Cliente c) {
        if (c != null) {
            box.setDisable(false);
            if (imgCliente != null) {
                Image sprite = obterImagemCliente(c.getIcone());
                if (sprite != null && imgCliente.getImage() != sprite) {
                    imgCliente.setImage(sprite);
                }
            }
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
            adicionarIngredientePorBotao((Button) event.getSource());
        }
    }

    private void adicionarIngredientePorBotao(Button btn) {
        animarCliqueBotao(btn);
        SoundManager.playIngrediente();
        String ingrediente = btn.getUserData() != null ? btn.getUserData().toString() : btn.getText();
        pratoAtual.add(ingrediente);
        listPratoMontado.getItems().add("➕ " + ingrediente);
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
            // Sucesso! Incrementa combo e calcula multiplicadores
            comboAtual++;
            double multComboMoedas = 1.0 + Math.min(comboAtual - 1, 4) * 0.10;
            double multComboPontos = 1.0 + Math.min(comboAtual - 1, 4) * 0.20;
            double multRush = (tempoRestanteSegundos <= 20) ? 1.5 : 1.0;
            double multTempero = temperoDouradoAtivo ? 2.0 : 1.0;
            double multCafe = (cafeSegundosRestantes > 0) ? 2.0 : 1.0;

            int moedas = (int) Math.round(c.getPedido().getRecompensaMoedas() * bonusGorjeta * multComboMoedas * multRush * multTempero);
            int pontos = (int) Math.round(c.getPedido().getRecompensaPontos() * bonusVelocidade * multComboPontos * multCafe);

            if (temperoDouradoAtivo) {
                temperoDouradoAtivo = false;
            }

            moedasGanhasRun += moedas;
            pontuacaoTotal += pontos;
            clientesAtendidosCount++;

            // Animação de pontuação flutuante e som de sucesso
            animarPontuacaoFlutuante(boxSlot, moedas, pontos);
            SoundManager.playSucesso();

            // Verificação de Conquistas (Achievements)
            AchievementService.verificarPrimeiroPrato(boxSlot);
            AchievementService.verificarAtendimentos(clientesAtendidosCount, boxSlot);

            String infoCombo = comboAtual >= 2 ? " | 🔥 Combo x" + comboAtual + "!" : "";
            lblMensagemStatus.setText("✅ Pedido de " + c.getNome() + " entregue! (+" + moedas + " Moedas)" + infoCombo);
            limparPrato();
            gerarNovoCliente(slot);
            atualizarIndicadoresDinamicos();
            atualizarPlacar();
        } else {
            // Tremor de erro visual na caixa do cliente, zera combo e som de erro
            comboAtual = 0;
            aplicarTremorErro(boxSlot);
            SoundManager.playErro();
            atualizarIndicadoresDinamicos();
            lblMensagemStatus.setText("❌ Receita incorreta! Combo zerado!");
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
        SoundManager.playVitoria();

        int nivelAnterior = 1;
        int nivelNovo = 1;

        Jogador jogador = context.getJogadorLogado();
        if (jogador != null) {
            nivelAnterior = jogador.getNivel();
            jogador.adicionarMoedas(moedasGanhasRun);
            jogador.adicionarReputacao(pontuacaoTotal / 15);
            nivelNovo = jogador.getNivel();
            context.salvarProgressoJogador();

            // Salvar no banco PostgreSQL
            Partida partida = new Partida(0, jogador.getId(), jogador.getNome(), pontuacaoTotal, clientesAtendidosCount, moedasGanhasRun, false, new Timestamp(System.currentTimeMillis()));
            partidaDAO.salvar(partida);
        }

        // Configurar animação de subida de nível ou desbloqueio do Boss (Nível 10)
        if (boxLevelUp != null) {
            if (nivelNovo > nivelAnterior) {
                boxLevelUp.setVisible(true);
                boxLevelUp.setManaged(true);

                if (nivelAnterior < 10 && nivelNovo >= 10) {
                    boxLevelUp.setStyle("-fx-background-color: rgba(230, 126, 34, 0.28); -fx-border-color: #ffa502; -fx-border-width: 2.5px; -fx-border-radius: 10px; -fx-background-radius: 10px; -fx-padding: 12px 20px; -fx-effect: dropshadow(three-pass-box, #ffa502, 14, 0.4, 0, 0);");
                    lblLevelUpTitulo.setText("👑 NÍVEL 10 ALCANÇADO — CRÍTICO DESBLOQUEADO!");
                    lblLevelUpTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffa502;");
                    lblLevelUpSubtitulo.setText("Anton Gourmet chegou! Acesse 'O Crítico' no Menu Principal!");
                    AchievementService.verificarReputacaoNivel10(rootPane);
                } else {
                    boxLevelUp.setStyle("-fx-background-color: rgba(46, 213, 115, 0.18); -fx-border-color: #2ed573; -fx-border-width: 2px; -fx-border-radius: 10px; -fx-background-radius: 10px; -fx-padding: 10px 18px;");
                    lblLevelUpTitulo.setText("⬆️ SUBIU DE NÍVEL! (Nível " + nivelAnterior + " ➔ Nível " + nivelNovo + ")");
                    lblLevelUpTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2ed573;");
                    if (nivelNovo < 10) {
                        lblLevelUpSubtitulo.setText("Faltam " + (10 - nivelNovo) + " níveis para desbloquear o Crítico Gastronômico!");
                    } else {
                        lblLevelUpSubtitulo.setText("Sua reputação na cozinha continua crescendo!");
                        AchievementService.verificarReputacaoNivel10(rootPane);
                    }
                }

                boxLevelUp.setScaleX(0.6);
                boxLevelUp.setScaleY(0.6);
                ScaleTransition stLevel = new ScaleTransition(Duration.millis(450), boxLevelUp);
                stLevel.setToX(1.0);
                stLevel.setToY(1.0);
                stLevel.setInterpolator(Interpolator.EASE_OUT);
                stLevel.setDelay(Duration.millis(200));
                stLevel.play();
            } else {
                boxLevelUp.setVisible(false);
                boxLevelUp.setManaged(false);
            }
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
    private void usarCafe() {
        if (qtdCafe <= 0) {
            lblMensagemStatus.setText("Você não tem Café Expresso Turbo! Compre na Loja.");
            return;
        }
        Jogador j = context.getJogadorLogado();
        if (j != null && itemDAO.consumirItemInventario(j.getId(), idCafe)) {
            qtdCafe--;
            cafeSegundosRestantes += 15;
            if (btnUsarCafe != null) animarCliqueBotao(btnUsarCafe);
            SoundManager.playSucesso();
            lblMensagemStatus.setText("☕ Café Expresso ativado! 2x Pontos e paciência 50% mais lenta por " + cafeSegundosRestantes + "s!");
            atualizarBotoesConsumiveis();
            atualizarIndicadoresDinamicos();
        }
    }

    @FXML
    private void usarSobremesa() {
        if (qtdSobremesa <= 0) {
            lblMensagemStatus.setText("Você não tem Sobremesa de Cortesia! Compre na Loja.");
            return;
        }
        Jogador j = context.getJogadorLogado();
        if (j != null && itemDAO.consumirItemInventario(j.getId(), idSobremesa)) {
            qtdSobremesa--;
            for (Cliente c : slotsClientes) {
                if (c != null) {
                    c.restaurarPaciencia(0.50);
                }
            }
            if (btnUsarSobremesa != null) animarCliqueBotao(btnUsarSobremesa);
            SoundManager.playSucesso();
            lblMensagemStatus.setText("🍰 Sobremesa servida! +50% de paciência para todos os clientes!");
            atualizarBotoesConsumiveis();
            atualizarVisualClientes();
        }
    }

    @FXML
    private void usarTempero() {
        if (qtdTempero <= 0) {
            lblMensagemStatus.setText("Você não tem Tempero Dourado! Compre na Loja.");
            return;
        }
        if (temperoDouradoAtivo) {
            lblMensagemStatus.setText("🧂 Tempero Dourado já está pronto para o próximo prato!");
            return;
        }
        Jogador j = context.getJogadorLogado();
        if (j != null && itemDAO.consumirItemInventario(j.getId(), idTempero)) {
            qtdTempero--;
            temperoDouradoAtivo = true;
            if (btnUsarTempero != null) animarCliqueBotao(btnUsarTempero);
            SoundManager.playSucesso();
            lblMensagemStatus.setText("🧂 Tempero Dourado aplicado! Próximo prato rende 2x Moedas!");
            atualizarBotoesConsumiveis();
            atualizarIndicadoresDinamicos();
        }
    }

    private void atualizarIndicadoresDinamicos() {
        if (lblCombo != null) {
            if (comboAtual >= 2) {
                lblCombo.setText("🔥 COMBO x" + comboAtual);
                lblCombo.setStyle("-fx-background-color: #e67e22; -fx-text-fill: #1e272e; -fx-font-weight: bold; -fx-font-size: 13px; -fx-padding: 4px 10px; -fx-background-radius: 6px;");
            } else {
                lblCombo.setText("Combo: x1");
                lblCombo.setStyle("-fx-background-color: #2f3542; -fx-text-fill: #a4b0be; -fx-font-weight: bold; -fx-font-size: 13px; -fx-padding: 4px 10px; -fx-background-radius: 6px; -fx-border-color: #57606f; -fx-border-radius: 6px;");
            }
        }

        if (lblRushHour != null) {
            boolean isRush = tempoRestanteSegundos <= 20 && tempoRestanteSegundos > 0;
            lblRushHour.setVisible(isRush);
            lblRushHour.setManaged(isRush);
            if (isRush) {
                boolean piscar = (System.currentTimeMillis() / 350) % 2 == 0;
                lblRushHour.setStyle("-fx-background-color: " + (piscar ? "#ff4757" : "#ffa502") + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 4px 10px; -fx-background-radius: 6px;");
            }
        }

        if (lblBuffAtivo != null) {
            List<String> buffs = new ArrayList<>();
            if (cafeSegundosRestantes > 0) buffs.add("☕ Turbo (" + cafeSegundosRestantes + "s)");
            if (temperoDouradoAtivo) buffs.add("🧂 2x Moedas");
            boolean temBuff = !buffs.isEmpty();
            lblBuffAtivo.setVisible(temBuff);
            lblBuffAtivo.setManaged(temBuff);
            if (temBuff) {
                lblBuffAtivo.setText(String.join(" | ", buffs));
            }
        }
    }

    @FXML
    private void abrirInventario() {
        App.abrirInventario(this::carregarConsumiveis);
    }

    @FXML
    private void alternarSom() {
        SoundManager.toggleMute();
        atualizarBotaoSom();
    }

    private void atualizarBotaoSom() {
        if (btnSom != null) {
            btnSom.setText(SoundManager.isMuted() ? "🔇 Mudo" : "🔊 Som");
        }
    }
}

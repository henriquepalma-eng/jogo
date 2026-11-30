package com.mycompany.mavenproject1.controller;

import com.mycompany.mavenproject1.App;
import com.mycompany.mavenproject1.dao.PartidaDAO;
import com.mycompany.mavenproject1.model.Jogador;
import com.mycompany.mavenproject1.model.Partida;
import com.mycompany.mavenproject1.model.Pedido;
import com.mycompany.mavenproject1.util.AchievementService;
import com.mycompany.mavenproject1.util.GameContext;
import javafx.animation.*;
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
 * Controller da Tela de Boss / Finalização com Animações e Game Juice.
 * Atende aos requisitos da Seção 4.5 e Seção 11 do Edital IFMS.
 */
public class BossController implements Initializable {

    @FXML private VBox cardCritico;
    @FXML private Label lblFaseBoss;
    @FXML private Label lblTempoBoss;
    @FXML private Label lblNomePratoCritico;
    @FXML private Label lblIngredientesCritico;
    @FXML private ProgressBar barPacienciaBoss;
    @FXML private Label lblMensagemCritico;

    @FXML private ListView<String> listPratoMontado;
    @FXML private VBox painelVitoria;
    @FXML private VBox painelDerrota;

    private final GameContext context = GameContext.getInstance();
    private final PartidaDAO partidaDAO = new PartidaDAO();

    private Timeline bossLoop;
    private double tempoRestante = 45.0;
    private int etapaAtual = 1; // 3 etapas para derrotar o Boss

    private final List<String> pratoMontado = new ArrayList<>();
    private final List<Pedido> etapasBoss = new ArrayList<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarDesafioBoss();
        iniciarBatalhaBoss();
    }

    private void configurarDesafioBoss() {
        etapasBoss.clear();
        // Etapa 1: Entrada refinada
        etapasBoss.add(new Pedido("1. Salada Gourmet Real", Arrays.asList("Alface", "Tomate", "Queijo", "Molho"), 100, 300, 35));
        // Etapa 2: Prato Principal Máximo
        etapasBoss.add(new Pedido("2. Grand Burger Imperial", Arrays.asList("Pão", "Hambúrguer", "Hambúrguer", "Queijo", "Tomate", "Molho"), 200, 500, 40));
        // Etapa 3: Banquete de Gala
        etapasBoss.add(new Pedido("3. Banquete Supremo", Arrays.asList("Pão", "Hambúrguer", "Queijo", "Batata Frita", "Refrigerante"), 300, 800, 45));
    }

    private void iniciarBatalhaBoss() {
        etapaAtual = 1;
        painelVitoria.setVisible(false);
        painelDerrota.setVisible(false);
        carregarEtapa(etapaAtual);

        if (bossLoop != null) bossLoop.stop();
        bossLoop = new Timeline(new KeyFrame(Duration.millis(500), e -> tickBoss()));
        bossLoop.setCycleCount(Timeline.INDEFINITE);
        bossLoop.play();
    }

    private void carregarEtapa(int etapa) {
        Pedido pedido = etapasBoss.get(etapa - 1);
        lblFaseBoss.setText("ETAPA " + etapa + " DE 3: AVALIAÇÃO DO CRÍTICO");
        lblNomePratoCritico.setText(pedido.getNomePrato());
        lblIngredientesCritico.setText("Ingredientes Exigidos: " + String.join(" + ", pedido.getIngredientes()));
        tempoRestante = pedido.getTempoMaximo();
        lblMensagemCritico.setText("O Crítico está aguardando com olhar severo... Não erre!");
        limparBancada();
    }

    private void tickBoss() {
        tempoRestante -= 0.5;
        lblTempoBoss.setText(String.format("%.0fs", Math.max(0, tempoRestante)));
        double progresso = Math.max(0, tempoRestante / etapasBoss.get(etapaAtual - 1).getTempoMaximo());
        barPacienciaBoss.setProgress(progresso);

        if (progresso < 0.25) {
            boolean tickPiscar = (System.currentTimeMillis() / 250) % 2 == 0;
            barPacienciaBoss.setStyle(tickPiscar ? "-fx-accent: #ff3838;" : "-fx-accent: #5e0b0b;");
            lblMensagemCritico.setText("⚠️ O Crítico está prestes a reprovar seu restaurante no guia!");
        } else {
            barPacienciaBoss.setStyle("-fx-accent: #e67e22;");
        }

        if (tempoRestante <= 0) {
            derrotaBoss();
        }
    }

    @FXML
    private void adicionarIngrediente(javafx.event.ActionEvent event) {
        if (event.getSource() instanceof Button) {
            Button btn = (Button) event.getSource();
            animarCliqueBotao(btn);
            String ingrediente = btn.getText();
            pratoMontado.add(ingrediente);
            listPratoMontado.getItems().add("✨ " + ingrediente);
        }
    }

    @FXML
    private void limparBancada() {
        pratoMontado.clear();
        listPratoMontado.getItems().clear();
    }

    @FXML
    private void servirAoCritico() {
        Pedido pedidoAtual = etapasBoss.get(etapaAtual - 1);
        if (pedidoAtual.verificarReceita(pratoMontado)) {
            animarEtapaConcluida();
            if (etapaAtual < 3) {
                etapaAtual++;
                lblMensagemCritico.setText("Prato aceito! O Crítico assentiu com a cabeça... Próximo pedido!");
                carregarEtapa(etapaAtual);
            } else {
                vitoriaBoss();
            }
        } else {
            if (cardCritico != null) {
                aplicarTremorErro(cardCritico);
            }
            lblMensagemCritico.setText("❌ O Crítico rejeitou seu prato! Receita incorreta! Corrija rápido!");
        }
    }

    // ==========================================
    // ANIMAÇÕES VISUAIS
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
        t1.setByX(-12);
        TranslateTransition t2 = new TranslateTransition(Duration.millis(40), node);
        t2.setByX(24);
        TranslateTransition t3 = new TranslateTransition(Duration.millis(40), node);
        t3.setByX(-24);
        TranslateTransition t4 = new TranslateTransition(Duration.millis(40), node);
        t4.setByX(12);
        SequentialTransition seq = new SequentialTransition(t1, t2, t3, t4);
        seq.play();

        String estiloOriginal = node.getStyle();
        node.setStyle(estiloOriginal + "; -fx-border-color: #ff3838; -fx-border-width: 3px;");
        Timeline flash = new Timeline(new KeyFrame(Duration.millis(400), e -> node.setStyle(estiloOriginal)));
        flash.play();
    }

    private void animarEtapaConcluida() {
        if (cardCritico == null) return;
        Label popup = new Label("⭐ PRATO APROVADO! ⭐");
        popup.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2ed573; -fx-effect: dropshadow(one-pass-box, black, 6, 0, 0, 2);");
        cardCritico.getChildren().add(popup);

        TranslateTransition tt = new TranslateTransition(Duration.millis(900), popup);
        tt.setByY(-30);
        FadeTransition ft = new FadeTransition(Duration.millis(900), popup);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);
        ParallelTransition pt = new ParallelTransition(tt, ft);
        pt.setOnFinished(e -> cardCritico.getChildren().remove(popup));
        pt.play();
    }

    private void vitoriaBoss() {
        if (bossLoop != null) bossLoop.stop();
        Jogador j = context.getJogadorLogado();
        if (j != null) {
            j.adicionarMoedas(500);
            j.adicionarReputacao(800);
            context.salvarProgressoJogador();

            Partida p = new Partida(0, j.getId(), j.getNome(), 2500, 3, 500, true, new Timestamp(System.currentTimeMillis()));
            partidaDAO.salvar(p);
            AchievementService.verificarVitoriaBoss(painelVitoria);
        }
        painelVitoria.setOpacity(0.0);
        painelVitoria.setVisible(true);
        FadeTransition ft = new FadeTransition(Duration.millis(400), painelVitoria);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();
    }

    private void derrotaBoss() {
        if (bossLoop != null) bossLoop.stop();
        painelDerrota.setOpacity(0.0);
        painelDerrota.setVisible(true);
        FadeTransition ft = new FadeTransition(Duration.millis(400), painelDerrota);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();
    }

    @FXML
    private void tentarNovamente() {
        iniciarBatalhaBoss();
    }

    @FXML
    private void voltarAoMenu() throws IOException {
        if (bossLoop != null) bossLoop.stop();
        App.setRoot("menu");
    }
}

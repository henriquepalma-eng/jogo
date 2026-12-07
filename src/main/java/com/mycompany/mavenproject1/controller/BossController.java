package com.mycompany.mavenproject1.controller;

import com.mycompany.mavenproject1.App;
import com.mycompany.mavenproject1.dao.PartidaDAO;
import com.mycompany.mavenproject1.model.Jogador;
import com.mycompany.mavenproject1.model.Partida;
import com.mycompany.mavenproject1.model.Pedido;
import com.mycompany.mavenproject1.util.AchievementService;
import com.mycompany.mavenproject1.util.GameContext;
import com.mycompany.mavenproject1.util.SoundManager;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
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
 * Controller da Tela de Boss com Diálogos Naturais e Efeito Typewriter.
 * Atende aos requisitos da Seção 4.5 e Seção 11 (História Envolvente).
 */
public class BossController implements Initializable {

    @FXML private StackPane rootPane;
    @FXML private VBox cardCritico;
    @FXML private Label lblFaseBoss;
    @FXML private Label lblTempoBoss;
    @FXML private Label lblNomePratoCritico;
    @FXML private Label lblIngredientesCritico;
    @FXML private ProgressBar barPacienciaBoss;
    @FXML private Label lblMensagemCritico;
    @FXML private Button btnSom;

    @FXML private ListView<String> listPratoMontado;
    @FXML private Button btnIng1, btnIng2, btnIng3, btnIng4, btnIng5, btnIng6, btnIng7, btnIng8;
    @FXML private Button btnLimpar;
    @FXML private Button btnServirCritico;
    @FXML private VBox painelDialogoInicial;
    @FXML private Label lblTextoDialogo;
    @FXML private Button btnIniciarAvaliacao;
    @FXML private VBox painelVitoria;
    @FXML private VBox painelDerrota;

    private final GameContext context = GameContext.getInstance();
    private final PartidaDAO partidaDAO = new PartidaDAO();

    private Timeline bossLoop;
    private Timeline typewriterTimeline;
    private static final double TEMPO_TOTAL_AVALIACAO = 90.0;
    private double tempoRestante = TEMPO_TOTAL_AVALIACAO;
    private int etapaAtual = 1;

    private final List<String> pratoMontado = new ArrayList<>();
    private final List<Pedido> etapasBoss = new ArrayList<>();

    private final String falaInicial = "Boa noite, Chef. Acompanho o crescimento do seu restaurante e vim avaliar a qualidade dos seus pratos pessoalmente. " +
            "Vou solicitar seis pedidos especiais em sequência dentro de 90 segundos. Prepare com atenção à receita e ao tempo de serviço. Quando estiver pronto, podemos começar.";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarDesafioBoss();
        configurarAtalhosTeclado();
        desativarFocoBotoes();
        atualizarBotaoSom();
        prepararCena();
        iniciarDialogoComDigitacao();
    }

    private void desativarFocoBotoes() {
        Button[] botoes = {btnIng1, btnIng2, btnIng3, btnIng4, btnIng5, btnIng6, btnIng7, btnIng8, btnLimpar, btnServirCritico};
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
        if ((painelVitoria != null && painelVitoria.isVisible()) ||
            (painelDerrota != null && painelDerrota.isVisible())) {
            return;
        }
        if (painelDialogoInicial != null && painelDialogoInicial.isVisible()) {
            if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) {
                iniciarAvaliacao();
                event.consume();
            }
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
            case SPACE: case DELETE: case BACK_SPACE:
                if (btnLimpar != null) animarCliqueBotao(btnLimpar);
                limparBancada();
                event.consume();
                return;
            case ENTER:
                if (btnServirCritico != null) animarCliqueBotao(btnServirCritico);
                servirAoCritico();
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

    private void configurarDesafioBoss() {
        etapasBoss.clear();
        etapasBoss.add(new Pedido("1. Entrada Crocante", Arrays.asList("Alface", "Tomate", "Queijo", "Molho"), 30, 150, TEMPO_TOTAL_AVALIACAO));
        etapasBoss.add(new Pedido("2. Duplo Cheddar Real", Arrays.asList("Pão", "Hambúrguer", "Hambúrguer", "Queijo", "Queijo"), 40, 200, TEMPO_TOTAL_AVALIACAO));
        etapasBoss.add(new Pedido("3. Porção Especial & Refri", Arrays.asList("Batata Frita", "Batata Frita", "Molho", "Refrigerante"), 45, 220, TEMPO_TOTAL_AVALIACAO));
        etapasBoss.add(new Pedido("4. Sanduíche Triplo da Casa", Arrays.asList("Pão", "Pão", "Hambúrguer", "Hambúrguer", "Queijo", "Alface", "Tomate"), 60, 300, TEMPO_TOTAL_AVALIACAO));
        etapasBoss.add(new Pedido("5. Combo Imperial", Arrays.asList("Pão", "Hambúrguer", "Hambúrguer", "Queijo", "Molho", "Batata Frita", "Refrigerante"), 70, 350, TEMPO_TOTAL_AVALIACAO));
        etapasBoss.add(new Pedido("6. Obra-Prima do Chef", Arrays.asList("Pão", "Pão", "Hambúrguer", "Hambúrguer", "Hambúrguer", "Queijo", "Queijo", "Molho"), 100, 500, TEMPO_TOTAL_AVALIACAO));
    }

    private void prepararCena() {
        etapaAtual = 1;
        tempoRestante = TEMPO_TOTAL_AVALIACAO;
        lblTempoBoss.setText(String.format("%.0fs", tempoRestante));
        barPacienciaBoss.setProgress(1.0);
        painelVitoria.setVisible(false);
        painelDerrota.setVisible(false);
        painelDialogoInicial.setVisible(true);
        painelDialogoInicial.setOpacity(1.0);
        carregarEtapa(etapaAtual);
    }

    private void iniciarDialogoComDigitacao() {
        lblTextoDialogo.setText("");
        if (typewriterTimeline != null) typewriterTimeline.stop();

        final StringBuilder sb = new StringBuilder();
        final int[] index = {0};

        typewriterTimeline = new Timeline(new KeyFrame(Duration.millis(22), e -> {
            if (index[0] < falaInicial.length()) {
                sb.append(falaInicial.charAt(index[0]));
                lblTextoDialogo.setText(sb.toString());
                index[0]++;
            } else {
                typewriterTimeline.stop();
            }
        }));
        typewriterTimeline.setCycleCount(falaInicial.length());
        typewriterTimeline.play();
    }

    @FXML
    private void iniciarAvaliacao() {
        if (typewriterTimeline != null) typewriterTimeline.stop();

        FadeTransition ft = new FadeTransition(Duration.millis(350), painelDialogoInicial);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);
        ft.setOnFinished(e -> {
            painelDialogoInicial.setVisible(false);
            iniciarContagemBoss();
        });
        ft.play();
    }

    private void iniciarContagemBoss() {
        lblMensagemCritico.setText("Avaliação em andamento: prepare a entrada com precisão.");
        if (bossLoop != null) bossLoop.stop();
        bossLoop = new Timeline(new KeyFrame(Duration.millis(500), e -> tickBoss()));
        bossLoop.setCycleCount(Timeline.INDEFINITE);
        bossLoop.play();
    }

    private void carregarEtapa(int etapa) {
        Pedido pedido = etapasBoss.get(etapa - 1);
        lblFaseBoss.setText("ETAPA " + etapa + " DE " + etapasBoss.size() + ": SEQUÊNCIA DO CRÍTICO");
        lblNomePratoCritico.setText(pedido.getNomePrato());
        lblIngredientesCritico.setText("Ingredientes Exigidos: " + String.join(" + ", pedido.getIngredientes()));
        limparBancada();
    }

    private void tickBoss() {
        tempoRestante -= 0.5;
        lblTempoBoss.setText(String.format("%.0fs", Math.max(0, tempoRestante)));
        double progresso = Math.max(0, tempoRestante / TEMPO_TOTAL_AVALIACAO);
        barPacienciaBoss.setProgress(progresso);

        if (progresso < 0.25) {
            boolean tickPiscar = (System.currentTimeMillis() / 250) % 2 == 0;
            barPacienciaBoss.setStyle(tickPiscar ? "-fx-accent: #ff3838;" : "-fx-accent: #5e0b0b;");
            lblMensagemCritico.setText("⚠️ Atenção: o tempo de tolerância para esta etapa está quase no fim.");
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
            adicionarIngredientePorBotao((Button) event.getSource());
        }
    }

    private void adicionarIngredientePorBotao(Button btn) {
        animarCliqueBotao(btn);
        SoundManager.playIngrediente();
        String ingrediente = btn.getUserData() != null ? btn.getUserData().toString() : btn.getText();
        pratoMontado.add(ingrediente);
        listPratoMontado.getItems().add("✨ " + ingrediente);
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
            animarEtapaConcluida(etapaAtual);
            if (etapaAtual < etapasBoss.size()) {
                SoundManager.playSucesso();
                etapaAtual++;
                lblMensagemCritico.setText("Prato " + (etapaAtual - 1) + "/" + etapasBoss.size() + " aprovado! Próximo pedido na sequência!");
                carregarEtapa(etapaAtual);
            } else {
                vitoriaBoss();
            }
        } else {
            if (cardCritico != null) {
                aplicarTremorErro(cardCritico);
            }
            SoundManager.playErro();
            lblMensagemCritico.setText("Receita incorreta. Verifique os ingredientes exigidos e monte novamente.");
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

    private void animarEtapaConcluida(int etapaAprovada) {
        if (cardCritico == null) return;
        Label popup = new Label("⭐ PRATO " + etapaAprovada + "/" + etapasBoss.size() + " APROVADO! ⭐");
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
        SoundManager.playVitoria();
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
        SoundManager.playDerrota();
        painelDerrota.setOpacity(0.0);
        painelDerrota.setVisible(true);
        FadeTransition ft = new FadeTransition(Duration.millis(400), painelDerrota);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();
    }

    @FXML
    private void tentarNovamente() {
        prepararCena();
        iniciarDialogoComDigitacao();
    }

    @FXML
    private void voltarAoMenu() throws IOException {
        if (bossLoop != null) bossLoop.stop();
        if (typewriterTimeline != null) typewriterTimeline.stop();
        App.setRoot("menu");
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

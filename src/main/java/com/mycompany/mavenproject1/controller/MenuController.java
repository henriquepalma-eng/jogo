package com.mycompany.mavenproject1.controller;

import com.mycompany.mavenproject1.App;
import com.mycompany.mavenproject1.dao.JogadorDAO;
import com.mycompany.mavenproject1.model.Jogador;
import com.mycompany.mavenproject1.util.GameContext;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controller da Tela de Menu Principal.
 * Atende aos requisitos da Seção 4.1 do Edital IFMS.
 */
public class MenuController implements Initializable {

    @FXML private Label lblNomeChef;
    @FXML private Label lblMoedas;
    @FXML private Label lblReputacao;
    @FXML private Label lblNivel;
    @FXML private Button btnBoss;

    private final GameContext context = GameContext.getInstance();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        atualizarDadosInterface();
    }

    private void atualizarDadosInterface() {
        Jogador j = context.getJogadorLogado();
        if (j != null) {
            lblNomeChef.setText(j.getNome());
            lblMoedas.setText(String.valueOf(j.getMoedas()));
            lblReputacao.setText(String.valueOf(j.getPontosReputacao()));
            lblNivel.setText("Nível " + j.getNivel());
        }

        if (btnBoss != null) {
            boolean desbloqueado = context.isBossDesbloqueado();
            btnBoss.setDisable(!desbloqueado);
            if (desbloqueado) {
                btnBoss.setText("🔓 O Crítico");
                btnBoss.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-weight: bold;");
            } else {
                btnBoss.setText("🔒 O Crítico (Nível 10)");
                btnBoss.setStyle("-fx-background-color: #2f3542; -fx-text-fill: #a4b0be; -fx-font-weight: bold;");
            }
        }
    }

    @FXML
    private void abrirGameplay() {
        abrirModalSelecaoChef();
    }

    private void abrirModalSelecaoChef() {
        Stage modal = new Stage();
        modal.initModality(Modality.APPLICATION_MODAL);
        if (lblNomeChef != null && lblNomeChef.getScene() != null) {
            modal.initOwner(lblNomeChef.getScene().getWindow());
        }
        modal.setTitle("Seleção de Chef");

        VBox root = new VBox(14);
        root.setStyle("-fx-background-color: #1e272e; -fx-padding: 20px; -fx-alignment: center;");
        root.setPrefWidth(540);
        root.setPrefHeight(450);

        Label lblTitulo = new Label("👨‍🍳 Escolha o seu Chef");
        lblTitulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #eccc68;");

        Label lblSub = new Label("Selecione um Chef salvo para continuar ou crie um novo:");
        lblSub.setStyle("-fx-font-size: 13px; -fx-text-fill: #dcdde1;");

        ListView<Jogador> listView = new ListView<>();
        listView.setStyle("-fx-background-color: #2f3542; -fx-control-inner-background: #2f3542;");
        listView.setPrefHeight(240);

        JogadorDAO dao = new JogadorDAO();
        List<Jogador> todos = dao.listarTodos();
        if (todos.isEmpty()) {
            Jogador def = dao.buscarOuCriar("Chef Henrique");
            todos.add(def);
        }
        listView.getItems().addAll(todos);

        Jogador atual = context.getJogadorLogado();
        if (atual != null) {
            for (Jogador j : todos) {
                if (j.getId() == atual.getId() || j.getNome().equalsIgnoreCase(atual.getNome())) {
                    listView.getSelectionModel().select(j);
                    break;
                }
            }
        }
        if (listView.getSelectionModel().getSelectedItem() == null && !todos.isEmpty()) {
            listView.getSelectionModel().selectFirst();
        }

        listView.setCellFactory(param -> new ListCell<Jogador>() {
            @Override
            protected void updateItem(Jogador item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText("👨‍🍳 " + item.getNome() + "  —  Nível " + item.getNivel()
                            + "  |  💰 " + item.getMoedas() + " Moedas  |  ⭐ " + item.getPontosReputacao() + " Reputação");
                    setStyle("-fx-text-fill: #ffffff; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 8px;");
                }
            }
        });

        listView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Jogador sel = listView.getSelectionModel().getSelectedItem();
                if (sel != null) {
                    iniciarComChef(modal, sel);
                }
            }
        });

        HBox boxBotoes = new HBox(12);
        boxBotoes.setAlignment(Pos.CENTER);

        Button btnNovo = new Button("➕ Novo Chef");
        btnNovo.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 9 16; -fx-background-radius: 8px; -fx-cursor: hand;");
        btnNovo.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Novo Chef");
            dialog.setHeaderText("Criar Novo Perfil de Chef");
            dialog.setContentText("Digite o nome do novo Chef:");
            dialog.initOwner(modal);
            Optional<String> res = dialog.showAndWait();
            res.ifPresent(nome -> {
                String nomeLimpo = nome.trim();
                if (!nomeLimpo.isEmpty()) {
                    Jogador novo = dao.buscarOuCriar(nomeLimpo);
                    iniciarComChef(modal, novo);
                }
            });
        });

        Button btnJogar = new Button("▶ Jogar");
        btnJogar.setStyle("-fx-background-color: #2ed573; -fx-text-fill: #1e272e; -fx-font-weight: bold; -fx-padding: 9 20; -fx-background-radius: 8px; -fx-cursor: hand; -fx-font-size: 14px;");
        btnJogar.setOnAction(e -> {
            Jogador sel = listView.getSelectionModel().getSelectedItem();
            if (sel != null) {
                iniciarComChef(modal, sel);
            } else {
                Alert a = new Alert(Alert.AlertType.WARNING, "Selecione um Chef na lista ou clique em 'Novo Chef'!");
                a.initOwner(modal);
                a.showAndWait();
            }
        });

        Button btnVoltar = new Button("Voltar");
        btnVoltar.setStyle("-fx-background-color: #57606f; -fx-text-fill: white; -fx-padding: 9 16; -fx-background-radius: 8px; -fx-cursor: hand;");
        btnVoltar.setOnAction(e -> modal.close());

        boxBotoes.getChildren().addAll(btnNovo, btnJogar, btnVoltar);
        root.getChildren().addAll(lblTitulo, lblSub, listView, boxBotoes);

        Scene scene = new Scene(root);
        modal.setScene(scene);
        modal.showAndWait();
    }

    private void iniciarComChef(Stage modal, Jogador chef) {
        context.setJogadorLogado(chef);
        atualizarDadosInterface();
        modal.close();
        try {
            App.setRoot("gameplay");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void abrirUpgrades() throws IOException {
        App.setRoot("upgrades");
    }

    @FXML
    private void abrirLoja() throws IOException {
        App.setRoot("loja");
    }

    @FXML
    private void abrirInventario() {
        App.abrirInventario();
    }

    @FXML
    private void abrirBoss() throws IOException {
        if (context.isBossDesbloqueado()) {
            App.setRoot("boss");
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Boss Bloqueado");
            alert.setHeaderText("Ainda não é hora do Crítico!");
            alert.setContentText("Complete turnos de trabalho e atinja o Nível 10 para desbloquear a visita do Crítico Gastronômico.");
            alert.showAndWait();
        }
    }

    @FXML
    private void abrirRanking() throws IOException {
        App.setRoot("ranking");
    }

    @FXML
    private void abrirConquistas() throws IOException {
        App.setRoot("conquistas");
    }

    @FXML
    private void abrirCreditos() throws IOException {
        App.setRoot("creditos");
    }

    @FXML
    private void encerrarJogo() {
        context.salvarProgressoJogador();
        Platform.exit();
        System.exit(0);
    }
}

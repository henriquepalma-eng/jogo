package com.mycompany.mavenproject1.controller;

import com.mycompany.mavenproject1.App;
import com.mycompany.mavenproject1.dao.ConquistaDAO;
import com.mycompany.mavenproject1.model.Conquista;
import com.mycompany.mavenproject1.model.Jogador;
import com.mycompany.mavenproject1.util.GameContext;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller da Tela de Conquistas (Achievements).
 * Atende ao item Bônus do Edital do IFMS.
 */
public class ConquistasController implements Initializable {

    @FXML private TableView<Conquista> tabelaConquistas;
    @FXML private TableColumn<Conquista, String> colIcone;
    @FXML private TableColumn<Conquista, String> colNome;
    @FXML private TableColumn<Conquista, String> colDescricao;
    @FXML private TableColumn<Conquista, Integer> colRecompensa;
    @FXML private TableColumn<Conquista, String> colStatus;
    @FXML private TableColumn<Conquista, String> colData;

    @FXML private Label lblTotalDesbloqueado;

    private final ConquistaDAO conquistaDAO = new ConquistaDAO();
    private final ObservableList<Conquista> conquistasList = FXCollections.observableArrayList();
    private static final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarColunas();
        carregarConquistas();
    }

    private void configurarColunas() {
        colIcone.setCellValueFactory(new PropertyValueFactory<>("icone"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colRecompensa.setCellValueFactory(new PropertyValueFactory<>("recompensaMoedas"));

        colStatus.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStatusVisual()));

        colData.setCellValueFactory(cellData -> {
            if (cellData.getValue().getDataDesbloqueio() != null) {
                return new SimpleStringProperty(sdf.format(cellData.getValue().getDataDesbloqueio()));
            }
            return new SimpleStringProperty("-");
        });

        tabelaConquistas.setItems(conquistasList);
    }

    public void carregarConquistas() {
        conquistasList.clear();
        Jogador j = GameContext.getInstance().getJogadorLogado();
        if (j != null) {
            List<Conquista> lista = conquistaDAO.listarTodasPorJogador(j.getId());
            conquistasList.addAll(lista);

            long desbloqueadas = lista.stream().filter(Conquista::isDesbloqueada).count();
            lblTotalDesbloqueado.setText(desbloqueadas + " de " + lista.size() + " Conquistas Desbloqueadas!");
        }
    }

    @FXML
    private void voltarAoMenu() throws IOException {
        App.setRoot("menu");
    }
}

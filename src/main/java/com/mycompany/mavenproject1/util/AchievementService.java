package com.mycompany.mavenproject1.util;

import com.mycompany.mavenproject1.dao.ConquistaDAO;
import com.mycompany.mavenproject1.model.Jogador;
import javafx.animation.*;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

/**
 * Gerenciador de Regras de Conquistas (Achievements).
 */
public class AchievementService {

    private static final ConquistaDAO conquistaDAO = new ConquistaDAO();

    public static void verificarPrimeiroPrato(Pane containerAlerta) {
        Jogador j = GameContext.getInstance().getJogadorLogado();
        if (j != null) {
            if (conquistaDAO.desbloquearConquista(j.getId(), "primeiro_prato")) {
                exibirBannerConquista(containerAlerta, "🍳 Conquista: Primeiro Serviço (+30 Moedas)!");
                j.adicionarMoedas(30);
            }
        }
    }

    public static void verificarAtendimentos(int totalAtendidos, Pane containerAlerta) {
        if (totalAtendidos >= 10) {
            Jogador j = GameContext.getInstance().getJogadorLogado();
            if (j != null) {
                if (conquistaDAO.desbloquearConquista(j.getId(), "chef_experiente")) {
                    exibirBannerConquista(containerAlerta, "⚡ Conquista: Hora do Rush (+50 Moedas)!");
                    j.adicionarMoedas(50);
                }
            }
        }
    }

    public static void verificarUpgradeComprado(Pane containerAlerta) {
        Jogador j = GameContext.getInstance().getJogadorLogado();
        if (j != null) {
            if (conquistaDAO.desbloquearConquista(j.getId(), "primeira_melhoria")) {
                exibirBannerConquista(containerAlerta, "🔨 Conquista: Primeira Reforma (+40 Moedas)!");
                j.adicionarMoedas(40);
            }
        }
    }

    public static void verificarItemComprado(Pane containerAlerta) {
        Jogador j = GameContext.getInstance().getJogadorLogado();
        if (j != null) {
            if (conquistaDAO.desbloquearConquista(j.getId(), "cliente_vip")) {
                exibirBannerConquista(containerAlerta, "🛒 Conquista: Cliente Satisfeito (+35 Moedas)!");
                j.adicionarMoedas(35);
            }
        }
    }

    public static void verificarVitoriaBoss(Pane containerAlerta) {
        Jogador j = GameContext.getInstance().getJogadorLogado();
        if (j != null) {
            if (conquistaDAO.desbloquearConquista(j.getId(), "estrela_michelin")) {
                exibirBannerConquista(containerAlerta, "👑 CONQUISTA ÉPICA: Estrela Michelin (+200 Moedas)!");
                j.adicionarMoedas(200);
            }
        }
    }

    public static void verificarReputacaoNivel10(Pane containerAlerta) {
        Jogador j = GameContext.getInstance().getJogadorLogado();
        if (j != null && j.getNivel() >= 10) {
            if (conquistaDAO.desbloquearConquista(j.getId(), "mestre_reputacao")) {
                exibirBannerConquista(containerAlerta, "🌟 Conquista: Bistrô Famoso - Nível 10 (+80 Moedas)!");
                j.adicionarMoedas(80);
            }
        }
    }

    private static void exibirBannerConquista(Pane container, String texto) {
        if (container == null) return;

        Label banner = new Label("🏆 " + texto);
        banner.setStyle("-fx-background-color: #f39c12; -fx-text-fill: #1e272e; -fx-font-weight: bold; " +
                        "-fx-padding: 10px 18px; -fx-background-radius: 8px; -fx-font-size: 14px; " +
                        "-fx-effect: dropshadow(three-pass-box, black, 8, 0, 0, 3);");

        banner.setLayoutX(container.getWidth() / 2 - 160);
        banner.setLayoutY(30);
        container.getChildren().add(banner);

        TranslateTransition tt = new TranslateTransition(Duration.millis(350), banner);
        tt.setFromY(-50);
        tt.setToY(0);

        FadeTransition ft = new FadeTransition(Duration.millis(800), banner);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);
        ft.setDelay(Duration.seconds(3.0));

        SequentialTransition seq = new SequentialTransition(tt, ft);
        seq.setOnFinished(e -> container.getChildren().remove(banner));
        seq.play();
    }
}

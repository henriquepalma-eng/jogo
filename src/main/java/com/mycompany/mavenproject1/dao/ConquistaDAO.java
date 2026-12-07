package com.mycompany.mavenproject1.dao;

import com.mycompany.mavenproject1.database.ConnectionFactory;
import com.mycompany.mavenproject1.model.Conquista;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para Conquistas (Achievements).
 */
public class ConquistaDAO {

    public ConquistaDAO() {
        garantirTabelasExistentes();
    }

    private void garantirTabelasExistentes() {
        String sql = "CREATE TABLE IF NOT EXISTS conquistas (" +
                     "id SERIAL PRIMARY KEY, " +
                     "chave VARCHAR(50) NOT NULL UNIQUE, " +
                     "nome VARCHAR(100) NOT NULL, " +
                     "descricao TEXT NOT NULL, " +
                     "icone VARCHAR(20) NOT NULL DEFAULT '🎖️', " +
                     "recompensa_moedas INT NOT NULL DEFAULT 50);" +
                     "CREATE TABLE IF NOT EXISTS jogador_conquistas (" +
                     "id SERIAL PRIMARY KEY, " +
                     "jogador_id INT NOT NULL REFERENCES jogadores(id) ON DELETE CASCADE, " +
                     "conquista_id INT NOT NULL REFERENCES conquistas(id) ON DELETE CASCADE, " +
                     "data_desbloqueio TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                     "CONSTRAINT uk_jogador_conquista UNIQUE (jogador_id, conquista_id));" +
                     "INSERT INTO conquistas (chave, nome, descricao, icone, recompensa_moedas) VALUES " +
                     "('primeiro_prato', 'Primeiro Serviço', 'Entregou com perfeição o primeiro pedido de um cliente.', '🍳', 30), " +
                     "('chef_experiente', 'Hora do Rush', 'Atendeu com sucesso 10 clientes durante a carreira.', '⚡', 50), " +
                     "('mestre_reputacao', 'Bistrô Famoso', 'Atingiu o Nível 10 de reputação e desbloqueou o Crítico.', '🌟', 80), " +
                     "('primeira_melhoria', 'Primeira Reforma', 'Evoluiu pela primeira vez um upgrade do restaurante.', '🔨', 40), " +
                     "('cliente_vip', 'Cliente Satisfeito', 'Comprou seu primeiro item ou consumível na loja.', '🛒', 35), " +
                     "('estrela_michelin', 'Estrela Michelin Conquistada', 'Derrotou o temido Crítico Gastronômico Anton Gourmet!', '👑', 200) " +
                     "ON CONFLICT (chave) DO NOTHING; " +
                     "UPDATE conquistas SET descricao = 'Atingiu o Nível 10 de reputação e desbloqueou o Crítico.' WHERE chave = 'mestre_reputacao';";

        try (Connection conn = ConnectionFactory.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            // Em caso de falha de conexão inicial ou erro de tabela
            System.err.println("Nota ConquistaDAO: " + e.getMessage());
        }
    }

    public List<Conquista> listarTodasPorJogador(int jogadorId) {
        List<Conquista> lista = new ArrayList<>();
        String sql = "SELECT c.*, jc.data_desbloqueio, " +
                     "CASE WHEN jc.id IS NOT NULL THEN true ELSE false END as desbloqueada " +
                     "FROM conquistas c " +
                     "LEFT JOIN jogador_conquistas jc ON c.id = jc.conquista_id AND jc.jogador_id = ? " +
                     "ORDER BY c.id ASC";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, jogadorId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Conquista(
                            rs.getInt("id"),
                            rs.getString("chave"),
                            rs.getString("nome"),
                            rs.getString("descricao"),
                            rs.getString("icone"),
                            rs.getInt("recompensa_moedas"),
                            rs.getBoolean("desbloqueada"),
                            rs.getTimestamp("data_desbloqueio")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar conquistas: " + e.getMessage());
            // Fallback para modo offline
            lista.add(new Conquista(1, "primeiro_prato", "Primeiro Serviço", "Entregou seu primeiro pedido.", "🍳", 30, true, new Timestamp(System.currentTimeMillis())));
            lista.add(new Conquista(2, "chef_experiente", "Hora do Rush", "Atendeu 10 clientes.", "⚡", 50, false, null));
            lista.add(new Conquista(3, "estrela_michelin", "Estrela Michelin Conquistada", "Derrotou o Crítico Anton Gourmet!", "👑", 200, false, null));
        }
        return lista;
    }

    public boolean desbloquearConquista(int jogadorId, String chave) {
        String sqlBusca = "SELECT c.id, c.recompensa_moedas, " +
                          "(SELECT COUNT(*) FROM jogador_conquistas WHERE jogador_id = ? AND conquista_id = c.id) as ja_tem " +
                          "FROM conquistas c WHERE c.chave = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlBusca)) {
            stmt.setInt(1, jogadorId);
            stmt.setString(2, chave);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int conquistaId = rs.getInt("id");
                    int recompensa = rs.getInt("recompensa_moedas");
                    boolean jaTem = rs.getInt("ja_tem") > 0;

                    if (!jaTem) {
                        // Grava desbloqueio
                        String sqlInsert = "INSERT INTO jogador_conquistas (jogador_id, conquista_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
                        try (PreparedStatement stmtInsert = conn.prepareStatement(sqlInsert)) {
                            stmtInsert.setInt(1, jogadorId);
                            stmtInsert.setInt(2, conquistaId);
                            stmtInsert.executeUpdate();
                        }

                        // Bonifica moedas do jogador
                        String sqlUpdateMoedas = "UPDATE jogadores SET moedas = moedas + ? WHERE id = ?";
                        try (PreparedStatement stmtMoedas = conn.prepareStatement(sqlUpdateMoedas)) {
                            stmtMoedas.setInt(1, recompensa);
                            stmtMoedas.setInt(2, jogadorId);
                            stmtMoedas.executeUpdate();
                        }
                        return true; // Desbloqueio inédito!
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao registrar conquista: " + e.getMessage());
        }
        return false;
    }
}

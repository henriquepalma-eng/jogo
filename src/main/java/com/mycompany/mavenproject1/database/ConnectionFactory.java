package com.mycompany.mavenproject1.database;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Fábrica de Conexões JDBC (ConnectionFactory).
 * Provê conexão com o banco de dados PostgreSQL.
 */
public class ConnectionFactory {

    public static Connection getConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    public static void fecharConexao() {
        DatabaseConnection.fecharConexao();
    }

    public static boolean testarConexao() {
        return DatabaseConnection.testarConexao();
    }
}

package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Banco {

    private static final String URL = "jdbc:sqlite:rpg.db";

    private Banco() {
    }

    public static Connection conectar() throws SQLException {
        Connection c = DriverManager.getConnection(URL);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
        }
        return c;
    }

    public static void iniciar() {
        try (Connection c = conectar(); Statement s = c.createStatement()) {
            s.execute("""
                CREATE TABLE IF NOT EXISTS usuario (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome TEXT NOT NULL UNIQUE COLLATE NOCASE,
                    senha_hash TEXT NOT NULL
                )""");
            s.execute("""
                CREATE TABLE IF NOT EXISTS ficha (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    dono_id INTEGER NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
                    nome TEXT NOT NULL,
                    descricao TEXT NOT NULL DEFAULT '',
                    hp_atual INTEGER NOT NULL DEFAULT 10,
                    hp_max INTEGER NOT NULL DEFAULT 10
                )""");
        } catch (SQLException e) {
            throw new RuntimeException("Não foi possível iniciar o banco de dados", e);
        }
    }
}
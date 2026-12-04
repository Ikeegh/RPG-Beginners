package db;
import org.mindrot.jbcrypt.BCrypt;
import modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UsuarioRepository {

    public void criar(String nome, String senha) {
        try (Connection c = Banco.conectar()) {
            try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM usuario WHERE nome = ?")) {
                ps.setString(1, nome);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new IllegalArgumentException("Esse nome de usuário já existe.");
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO usuario(nome, senha_hash) VALUES(?, ?)")) {
                ps.setString(1, nome);
                ps.setString(2, BCrypt.hashpw(senha, BCrypt.gensalt()));
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Usuario> autenticar(String nome, String senha) {
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id, nome, senha_hash FROM usuario WHERE nome = ?")) {
            ps.setString(1, nome);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && BCrypt.checkpw(senha, rs.getString("senha_hash"))) {
                    return Optional.of(new Usuario(rs.getLong("id"), rs.getString("nome")));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

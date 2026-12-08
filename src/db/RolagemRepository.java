package db;

import modelo.Rolagem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RolagemRepository implements ExcluivelPorCampanha {

    public RolagemRepository() {
        garantirTabela();
    }

    private void garantirTabela() {
        try (Connection c = Banco.conectar(); Statement st = c.createStatement()) {
            st.execute("""
                    CREATE TABLE IF NOT EXISTS rolagem (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        campanha_id INTEGER NOT NULL,
                        usuario_id INTEGER NOT NULL,
                        lados INTEGER NOT NULL,
                        bonus INTEGER NOT NULL,
                        resultado INTEGER NOT NULL
                    )""");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void registrar(long campanhaId, long usuarioId, int lados, int bonus, int resultado) {
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO rolagem(campanha_id, usuario_id, lados, bonus, resultado) VALUES(?, ?, ?, ?, ?)")) {
            ps.setLong(1, campanhaId);
            ps.setLong(2, usuarioId);
            ps.setInt(3, lados);
            ps.setInt(4, bonus);
            ps.setInt(5, resultado);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // As últimas rolagens da mais antiga para a mais nova.
    public List<Rolagem> listarApos(long campanhaId, long ultimoId, int limite) {
        String sql = """
                SELECT * FROM (
                    SELECT r.id, r.usuario_id, u.nome, r.lados, r.bonus, r.resultado
                    FROM rolagem r
                    JOIN usuario u ON u.id = r.usuario_id
                    WHERE r.campanha_id = ? AND r.id > ?
                    ORDER BY r.id DESC
                    LIMIT ?
                ) ORDER BY id ASC""";
        List<Rolagem> lista = new ArrayList<>();
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, campanhaId);
            ps.setLong(2, ultimoId);
            ps.setInt(3, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Rolagem(rs.getLong("id"), rs.getLong("usuario_id"), rs.getString("nome"),
                            rs.getInt("lados"), rs.getInt("bonus"), rs.getInt("resultado")));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void excluirDaCampanha(long campanhaId) {
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement("DELETE FROM rolagem WHERE campanha_id = ?")) {
            ps.setLong(1, campanhaId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

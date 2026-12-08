package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class AnotacaoRepository implements ExcluivelPorCampanha {

    public AnotacaoRepository() {
        garantirTabela();
    }

    private void garantirTabela() {
        try (Connection c = Banco.conectar(); Statement st = c.createStatement()) {
            st.execute("""
                    CREATE TABLE IF NOT EXISTS anotacao (
                        campanha_id INTEGER NOT NULL,
                        usuario_id INTEGER NOT NULL,
                        texto TEXT NOT NULL DEFAULT '',
                        PRIMARY KEY (campanha_id, usuario_id)
                    )""");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public String buscar(long campanhaId, long usuarioId) {
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT texto FROM anotacao WHERE campanha_id = ? AND usuario_id = ?")) {
            ps.setLong(1, campanhaId);
            ps.setLong(2, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("texto") : "";
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void salvar(long campanhaId, long usuarioId, String texto) {
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT OR REPLACE INTO anotacao(campanha_id, usuario_id, texto) VALUES(?, ?, ?)")) {
            ps.setLong(1, campanhaId);
            ps.setLong(2, usuarioId);
            ps.setString(3, texto);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void excluirDaCampanha(long campanhaId) {
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement("DELETE FROM anotacao WHERE campanha_id = ?")) {
            ps.setLong(1, campanhaId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

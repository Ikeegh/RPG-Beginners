package db;

import modelo.Campanha;
import modelo.Ficha;
import modelo.Participante;
import java.util.Optional;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class CampanhaRepository implements RepositorioExcluivel<Campanha> {

    public CampanhaRepository() {
        garantirTabelas();
    }

    private void garantirTabelas() {
        try (Connection c = Banco.conectar(); Statement st = c.createStatement()) {
            st.execute("""
                    CREATE TABLE IF NOT EXISTS campanha (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        mestre_id INTEGER NOT NULL,
                        nome TEXT NOT NULL,
                        descricao TEXT NOT NULL DEFAULT '',
                        codigo TEXT NOT NULL UNIQUE
                    )""");
            st.execute("""
                    CREATE TABLE IF NOT EXISTS participacao (
                        campanha_id INTEGER NOT NULL,
                        usuario_id INTEGER NOT NULL,
                        ficha_id INTEGER NOT NULL,
                        PRIMARY KEY (campanha_id, usuario_id)
                    )""");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Campanha criar(long mestreId, String nome, String descricao) {
        for (int tentativa = 0; tentativa < 10; tentativa++) {
            String codigo = String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
            try (Connection c = Banco.conectar();
                 PreparedStatement ps = c.prepareStatement(
                         "INSERT INTO campanha(mestre_id, nome, descricao, codigo) VALUES(?, ?, ?, ?)",
                         Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, mestreId);
                ps.setString(2, nome);
                ps.setString(3, descricao);
                ps.setString(4, codigo);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    return new Campanha(rs.getLong(1), mestreId, nome, descricao, codigo);
                }
            } catch (SQLException e) {
                if (e.getMessage() != null && e.getMessage().contains("UNIQUE")) {
                    continue; // tenta outro código se for repetido
                }
                throw new RuntimeException(e);
            }
        }
        throw new IllegalStateException("Não foi possível gerar um código único para a campanha.");
    }

    public List<Campanha> listarComoMestre(long usuarioId) {
        return consultar("SELECT * FROM campanha WHERE mestre_id = ? ORDER BY nome", usuarioId);
    }

    public List<Campanha> listarComoJogador(long usuarioId) {
        return consultar("""
                SELECT c.* FROM campanha c
                JOIN participacao p ON p.campanha_id = c.id
                WHERE p.usuario_id = ?
                ORDER BY c.nome""", usuarioId);
    }

    @Override
    public void excluir(long campanhaId) {
        List<ExcluivelPorCampanha> dependentes = List.of(new RolagemRepository(), new AnotacaoRepository()); // Interface sendo utilizada
        for (ExcluivelPorCampanha d : dependentes) {
            d.excluirDaCampanha(campanhaId);
        }
        try (Connection c = Banco.conectar()) {
            c.setAutoCommit(false);
            try (PreparedStatement p1 = c.prepareStatement("DELETE FROM participacao WHERE campanha_id = ?");
                 PreparedStatement p2 = c.prepareStatement("DELETE FROM campanha WHERE id = ?")) {
                p1.setLong(1, campanhaId);
                p1.executeUpdate();
                p2.setLong(1, campanhaId);
                p2.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void sair(long campanhaId, long usuarioId) {
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM participacao WHERE campanha_id = ? AND usuario_id = ?")) {
            ps.setLong(1, campanhaId);
            ps.setLong(2, usuarioId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Campanha> consultar(String sql, long usuarioId) {
        List<Campanha> lista = new ArrayList<>();
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Campanha(
                            rs.getLong("id"), rs.getLong("mestre_id"), rs.getString("nome"),
                            rs.getString("descricao"), rs.getString("codigo")));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public Optional<Campanha> buscarPorCodigo(String codigo) {
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM campanha WHERE codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Campanha(
                            rs.getLong("id"), rs.getLong("mestre_id"), rs.getString("nome"),
                            rs.getString("descricao"), rs.getString("codigo")));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Campanha> buscarPorId(long id) {
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM campanha WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Campanha(
                            rs.getLong("id"), rs.getLong("mestre_id"), rs.getString("nome"),
                            rs.getString("descricao"), rs.getString("codigo")));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean participa(long campanhaId, long usuarioId) {
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT 1 FROM participacao WHERE campanha_id = ? AND usuario_id = ?")) {
            ps.setLong(1, campanhaId);
            ps.setLong(2, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Entra na campanha pelo código com a ficha escolhida. Joga IllegalArgumentException se não der.
    public Campanha entrar(String codigo, long usuarioId, long fichaId) {
        Campanha campanha = buscarPorCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException("Nenhuma campanha encontrada com esse código."));
        if (campanha.mestreId() == usuarioId) {
            throw new IllegalArgumentException("Você é o mestre dessa campanha.");
        }
        if (participa(campanha.id(), usuarioId)) {
            throw new IllegalArgumentException("Você já participa dessa campanha.");
        }
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO participacao(campanha_id, usuario_id, ficha_id) VALUES(?, ?, ?)")) {
            ps.setLong(1, campanha.id());
            ps.setLong(2, usuarioId);
            ps.setLong(3, fichaId);
            ps.executeUpdate();
            return campanha;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Participante> listarParticipantes(long campanhaId) {
        String sql = """
            SELECT u.nome AS jogador, f.id, f.dono_id, f.nome, f.descricao, f.hp_atual, f.hp_max,
                   f.defesa, f.nivel
            FROM participacao p
            JOIN ficha f ON f.id = p.ficha_id
            JOIN usuario u ON u.id = p.usuario_id
            WHERE p.campanha_id = ?
            ORDER BY u.nome""";
        List<Participante> lista = new ArrayList<>();
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, campanhaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Ficha ficha = new Ficha(rs.getLong("id"), rs.getLong("dono_id"), rs.getString("nome"),
                            rs.getString("descricao"), rs.getInt("hp_atual"), rs.getInt("hp_max"));
                    lista.add(new Participante(rs.getString("jogador"), ficha, rs.getInt("defesa"), rs.getInt("nivel")));;
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void atualizar(long campanhaId, String nome, String descricao) {
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE campanha SET nome = ?, descricao = ? WHERE id = ?")) {
            ps.setString(1, nome);
            ps.setString(2, descricao);
            ps.setLong(3, campanhaId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void removerParticipacoesDaFicha(long fichaId) {
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement("DELETE FROM participacao WHERE ficha_id = ?")) {
            ps.setLong(1, fichaId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
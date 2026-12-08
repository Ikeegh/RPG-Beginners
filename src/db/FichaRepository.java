package db;

import modelo.Ficha;
import modelo.Atributo;
import modelo.FichaDetalhes;
import modelo.Pericia;
import modelo.Regras;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;
import java.util.stream.Collectors;

public class FichaRepository implements RepositorioExcluivel<Ficha> {

    public Ficha criar(long donoId, String nome, String descricao) {
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO ficha(dono_id, nome, descricao, hp_atual, hp_max, defesa, nivel) "
                             + "VALUES(?, ?, ?, ?, ?, ?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, donoId);
            ps.setString(2, nome);
            ps.setString(3, descricao);
            ps.setInt(4, Regras.HP_INICIAL);
            ps.setInt(5, Regras.HP_INICIAL);
            ps.setInt(6, Regras.DEFESA_INICIAL);
            ps.setInt(7, Regras.NIVEL_INICIAL);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return new Ficha(rs.getLong(1), donoId, nome, descricao, Regras.HP_INICIAL, Regras.HP_INICIAL);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Ficha> listarDoUsuario(long donoId) {
        List<Ficha> lista = new ArrayList<>();
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM ficha WHERE dono_id = ? ORDER BY nome")) {
            ps.setLong(1, donoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Ficha(
                            rs.getLong("id"), rs.getLong("dono_id"), rs.getString("nome"),
                            rs.getString("descricao"), rs.getInt("hp_atual"), rs.getInt("hp_max")));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Ficha> buscarPorId(long id) {
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM ficha WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Ficha(
                            rs.getLong("id"), rs.getLong("dono_id"), rs.getString("nome"),
                            rs.getString("descricao"), rs.getInt("hp_atual"), rs.getInt("hp_max")));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void excluir(long fichaId) {
        new CampanhaRepository().removerParticipacoesDaFicha(fichaId);
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement("DELETE FROM ficha WHERE id = ?")) {
            ps.setLong(1, fichaId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public FichaRepository() {
        garantirColunas();
    }

    // Adiciona as colunas novas na tabela ficha se ainda não existirem.
    private void garantirColunas() {
        String[][] novas = {
                {"forca", "INTEGER NOT NULL DEFAULT 0"},
                {"destreza", "INTEGER NOT NULL DEFAULT 0"},
                {"constituicao", "INTEGER NOT NULL DEFAULT 0"},
                {"inteligencia", "INTEGER NOT NULL DEFAULT 0"},
                {"sabedoria", "INTEGER NOT NULL DEFAULT 0"},
                {"carisma", "INTEGER NOT NULL DEFAULT 0"},
                {"pericias", "TEXT NOT NULL DEFAULT ''"},
                {"inventario", "TEXT NOT NULL DEFAULT ''"},
                {"aparencia", "TEXT NOT NULL DEFAULT ''"},
                {"personalidade", "TEXT NOT NULL DEFAULT ''"},
                {"historia", "TEXT NOT NULL DEFAULT ''"},
                {"defesa", "INTEGER NOT NULL DEFAULT 0"},
                {"nivel", "INTEGER NOT NULL DEFAULT 1"}
        };
        try (Connection c = Banco.conectar(); Statement st = c.createStatement()) {
            Set<String> existentes = new HashSet<>();
            try (ResultSet rs = st.executeQuery("PRAGMA table_info(ficha)")) {
                while (rs.next()) {
                    existentes.add(rs.getString("name"));
                }
            }
            for (String[] coluna : novas) {
                if (!existentes.contains(coluna[0])) {
                    st.execute("ALTER TABLE ficha ADD COLUMN " + coluna[0] + " " + coluna[1]);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public FichaDetalhes buscarDetalhes(long fichaId) {
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM ficha WHERE id = ?")) {
            ps.setLong(1, fichaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException("Ficha não encontrada: " + fichaId);
                }
                Map<Atributo, Integer> atributos = new EnumMap<>(Atributo.class);
                for (Atributo a : Atributo.values()) {
                    atributos.put(a, rs.getInt(a.coluna()));
                }
                Set<Pericia> treinadas = EnumSet.noneOf(Pericia.class);
                String salvas = rs.getString("pericias");
                if (salvas != null && !salvas.isBlank()) {
                    for (String nome : salvas.split(",")) {
                        treinadas.add(Pericia.valueOf(nome));
                    }
                }
                return new FichaDetalhes(atributos, treinadas,
                        rs.getString("inventario"), rs.getString("aparencia"),
                        rs.getString("personalidade"), rs.getString("historia"),
                        rs.getString("descricao"), // descricao vira anotações
                        rs.getInt("hp_atual"), rs.getInt("hp_max"),
                        rs.getInt("defesa"), rs.getInt("nivel"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void salvarPagina1(long fichaId, Map<Atributo, Integer> atributos,
                              Set<Pericia> treinadas, String inventario) {
        String sql = "UPDATE ficha SET forca = ?, destreza = ?, constituicao = ?, "
                + "inteligencia = ?, sabedoria = ?, carisma = ?, pericias = ?, inventario = ? WHERE id = ?";
        try (Connection c = Banco.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            for (Atributo a : Atributo.values()) {
                ps.setInt(i++, atributos.get(a));
            }
            ps.setString(i++, treinadas.stream().map(Pericia::name).collect(Collectors.joining(",")));
            ps.setString(i++, inventario);
            ps.setLong(i, fichaId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void salvarPagina2(long fichaId, String aparencia, String personalidade,
                              String historia, String anotacoes) {
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE ficha SET aparencia = ?, personalidade = ?, historia = ?, descricao = ? WHERE id = ?")) {
            ps.setString(1, aparencia);
            ps.setString(2, personalidade);
            ps.setString(3, historia);
            ps.setString(4, anotacoes);
            ps.setLong(5, fichaId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void atualizarHp(long fichaId, int hpAtual) {
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement("UPDATE ficha SET hp_atual = ? WHERE id = ?")) {
            ps.setInt(1, hpAtual);
            ps.setLong(2, fichaId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void atualizarDefesa(long fichaId, int defesa) {
        atualizarInteiro("defesa", fichaId, defesa);
    }

    public void atualizarNivel(long fichaId, int nivel) {
        atualizarInteiro("nivel", fichaId, nivel);
    }

    private void atualizarInteiro(String coluna, long fichaId, int valor) {
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement("UPDATE ficha SET " + coluna + " = ? WHERE id = ?")) {
            ps.setInt(1, valor);
            ps.setLong(2, fichaId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void atualizar(long fichaId, String nome, String descricao) {
        try (Connection c = Banco.conectar();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE ficha SET nome = ?, descricao = ? WHERE id = ?")) {
            ps.setString(1, nome);
            ps.setString(2, descricao);
            ps.setLong(3, fichaId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

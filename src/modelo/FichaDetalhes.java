package modelo;

import java.util.Map;
import java.util.Set;

public record FichaDetalhes(Map<Atributo, Integer> atributos,
                            Set<Pericia> periciasTreinadas,
                            String inventario,
                            String aparencia,
                            String personalidade,
                            String historia,
                            String anotacoes,
                            int hpAtual,
                            int hpMax,
                            int defesa,
                            int nivel) {
}

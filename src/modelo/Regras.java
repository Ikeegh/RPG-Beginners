package modelo;

public final class Regras {

    public static final int BONUS_TREINADO = 2;
    public static final int HP_INICIAL = 20;
    public static final int NIVEL_MINIMO = 1;
    public static final int PONTOS_BASE = 50;       // pontos de atributo no nível mínimo
    public static final int PONTOS_POR_NIVEL = 2;
    public static final int DEFESA_INICIAL = 0;
    public static final int NIVEL_INICIAL = 1;

    private Regras() {}

    public static int pontosTotais(int nivel) {
        return PONTOS_BASE + PONTOS_POR_NIVEL * (nivel - NIVEL_MINIMO);
    }

    public static int modificador(int valor) {
        return Math.floorDiv(valor, 2) - 5;
    }
}

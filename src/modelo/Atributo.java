package modelo;

import java.util.Locale;

public enum Atributo {
    FORCA, DESTREZA, CONSTITUICAO, INTELIGENCIA, SABEDORIA, CARISMA;

    public String coluna() {
        return name().toLowerCase(Locale.ROOT);
    }
}

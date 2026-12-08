package modelo;

public enum Pericia {
    LUTA(Atributo.FORCA),
    AGILIDADE(Atributo.DESTREZA),
    DRAMA(Atributo.CARISMA),
    ATLETISMO(Atributo.FORCA),
    PERCEPCAO(Atributo.SABEDORIA),
    AUTORIDADE(Atributo.CARISMA),
    INTUICAO(Atributo.SABEDORIA),
    RESISTENCIA(Atributo.CONSTITUICAO),
    INVESTIGACAO(Atributo.INTELIGENCIA),
    PONTARIA(Atributo.DESTREZA);

    private final Atributo atributo;

    Pericia(Atributo atributo) {
        this.atributo = atributo;
    }

    public Atributo atributo() {
        return atributo;
    }
}

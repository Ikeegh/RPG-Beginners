package modelo;

public record Ficha(long id, long donoId, String nome, String descricao, int hpAtual, int hpMax) {
    @Override
    public String toString() {
        return nome;
    }
}
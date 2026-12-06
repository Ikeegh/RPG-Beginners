package modelo;

public record Rolagem(long id, long usuarioId, String nomeUsuario, int lados, int bonus, int resultado) {
    public int total() {
        return resultado + bonus;
    }
}

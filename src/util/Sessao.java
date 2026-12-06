package util;
import modelo.Usuario;

public final class Sessao {

    private static Usuario usuario;

    private Sessao() {
    }

    public static Usuario getUsuario() {
        return usuario;
    }

    public static void entrar(Usuario u) {
        usuario = u;
    }

    public static void encerrar() {
        usuario = null;
    }
}

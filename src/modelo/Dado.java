package modelo;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public abstract class Dado {

    public abstract int getLados();

    public int rolar() {
        return ThreadLocalRandom.current().nextInt(1, getLados() + 1);
    }

    public String getNome() {
        return "d" + getLados();
    }

    public static List<Dado> todos() {
        return List.of(new D4(), new D6(), new D8(), new D10(), new D12(), new D20());
    }

    // o ComboBox mostra o texto devolvido aqui
    @Override
    public String toString() {
        return getNome();
    }
}

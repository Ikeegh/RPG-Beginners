package util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;

import java.io.IOException;

public final class Navegador {

    private Navegador() {
    }

    // Troca a tela e devolve o controller dela, caso você queira passar dados.
    // Quem só quer trocar de tela pode ignorar o retorno.
    public static <T> T irPara(Node noDaTelaAtual, String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(Navegador.class.getResource(fxml));
            Parent raiz = loader.load();
            noDaTelaAtual.getScene().setRoot(raiz);
            return loader.getController();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
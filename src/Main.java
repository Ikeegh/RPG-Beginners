import db.Banco;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage palco) throws IOException {
        Banco.iniciar();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
        palco.setScene(new Scene(loader.load()));
        palco.setTitle("Fichas de RPG");
        palco.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

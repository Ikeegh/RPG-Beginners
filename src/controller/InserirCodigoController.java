package controller;

import db.CampanhaRepository;
import db.FichaRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import modelo.Campanha;
import modelo.Ficha;
import util.Navegador;
import util.Sessao;

public class InserirCodigoController {

    @FXML private TextField campoCodigo;
    @FXML private ComboBox<Ficha> comboFicha;

    private final CampanhaRepository campanhas = new CampanhaRepository();
    private final FichaRepository fichas = new FichaRepository();

    @FXML
    private void initialize() {
        comboFicha.getItems().setAll(fichas.listarDoUsuario(Sessao.getUsuario().id()));
        comboFicha.setPromptText("Escolha uma ficha");
        campoCodigo.setTextFormatter(new TextFormatter<String>(
                mudanca -> mudanca.getControlNewText().matches("\\d{0,6}") ? mudanca : null));
    }

    @FXML
    private void entrar() {
        String codigo = campoCodigo.getText().trim();
        Ficha ficha = comboFicha.getValue();

        if (codigo.length() != 6) {
            avisar("O código da campanha tem 6 dígitos.");
            return;
        }
        if (ficha == null) {
            avisar("Escolha uma ficha para entrar na campanha. Se você ainda não tem nenhuma, crie uma na aba Fichas.");
            return;
        }

        Campanha campanha;
        try {
            campanha = campanhas.entrar(codigo, Sessao.getUsuario().id(), ficha.id());
        } catch (IllegalArgumentException e) {
            avisar(e.getMessage());
            return;
        }
        VisualizarCampanhaController tela = Navegador.irPara(campoCodigo, "/visualizar-campanha.fxml");
        tela.configurar(campanha);
    }

    @FXML
    private void cancelar() {
        Navegador.irPara(campoCodigo, "/campanhas.fxml");
    }

    private void avisar(String mensagem) {
        new Alert(Alert.AlertType.WARNING, mensagem).showAndWait();
    }
}

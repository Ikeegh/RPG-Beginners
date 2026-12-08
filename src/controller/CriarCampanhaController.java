package controller;

import db.CampanhaRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import util.Navegador;
import util.Sessao;

public class CriarCampanhaController {

    private static final int TAMANHO_MAX_NOME = 40;

    @FXML private TextField campoNome;
    @FXML private TextArea campoDescricao;

    private final CampanhaRepository campanhas = new CampanhaRepository();

    @FXML
    private void criar() {
        String nome = campoNome.getText().trim();
        String descricao = campoDescricao.getText().trim();

        if (nome.isEmpty()) {
            avisar("Dê um nome à campanha.");
            return;
        }
        if (nome.length() > TAMANHO_MAX_NOME) {
            avisar("O nome pode ter no máximo " + TAMANHO_MAX_NOME + " caracteres.");
            return;
        }

        campanhas.criar(Sessao.getUsuario().id(), nome, descricao);
        voltar();
    }

    @FXML
    private void cancelar() {
        voltar();
    }

    private void voltar() {
        Navegador.irPara(campoNome, "/campanhas.fxml");
    }

    private void avisar(String mensagem) {
        new Alert(Alert.AlertType.WARNING, mensagem).showAndWait();
    }
}

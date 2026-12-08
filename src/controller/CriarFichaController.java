package controller;

import db.FichaRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import util.Navegador;
import util.Sessao;

public class CriarFichaController {

    private static final int TAMANHO_MAX_NOME = 30;

    @FXML private TextField campoNome;
    @FXML private TextArea campoDescricao;

    private final FichaRepository fichas = new FichaRepository();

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

        fichas.criar(Sessao.getUsuario().id(), nome, descricao);
        voltar();
    }

    @FXML
    private void cancelar() {
        voltar();
    }

    private void voltar() {
        Navegador.irPara(campoNome, "/sessao.fxml");
    }

    private void avisar(String mensagem) {
        new Alert(Alert.AlertType.WARNING, mensagem).showAndWait();
    }
}
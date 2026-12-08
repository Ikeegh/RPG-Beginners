package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import modelo.Ficha;

public class CartaoFichaController {

    @FXML private Label personagem;

    private Ficha ficha;
    private SessaoController tela;

    public void configurar(Ficha ficha, SessaoController tela) {
        this.ficha = ficha;
        this.tela = tela;
        personagem.setText(ficha.nome());
    }

    @FXML
    private void editar() {
        tela.editarFicha(ficha);
    }

    @FXML
    private void excluir() {
        tela.excluirFicha(ficha);
    }
}

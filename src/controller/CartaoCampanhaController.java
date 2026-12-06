package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import modelo.Campanha;

public class CartaoCampanhaController {

    @FXML private Label nome;
    @FXML private Button abrirCampanha;
    @FXML private Button remover;

    private Campanha campanha;
    private CampanhasController tela;

    public void configurar(Campanha campanha, boolean comoMestre, CampanhasController tela) {
        this.campanha = campanha;
        this.tela = tela;
        nome.setText(campanha.nome());
        abrirCampanha.setText(comoMestre ? "✒" : "▶");
        remover.setText(comoMestre ? "🗑" : "↪");
    }

    @FXML
    private void abrir() {
        tela.abrirCampanha(campanha);
    }

    @FXML
    private void remover() {
        tela.removerCampanha(campanha);
    }
}
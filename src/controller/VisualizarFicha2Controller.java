package controller;

import db.FichaRepository;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.util.Duration;
import modelo.Ficha;
import modelo.FichaDetalhes;
import util.Navegador;
import util.Sessao;

import java.util.List;

public class VisualizarFicha2Controller {

    @FXML private Label lblJogador, lblNome;
    @FXML private TextArea txtAparencia, txtPersonalidade, txtHistoria, txtAnotacoes;
    @FXML private Label lblHp, lblDefesa, lblNivel;

    private final FichaRepository fichas = new FichaRepository();
    private final PauseTransition atrasoSalvar = new PauseTransition(Duration.millis(600));

    private Ficha ficha;

    @FXML
    private void initialize() {
        atrasoSalvar.setOnFinished(e -> salvar());
    }

    public void configurar(Ficha ficha) {
        this.ficha = ficha;
        lblJogador.setText(Sessao.getUsuario().nome());
        lblNome.setText(ficha.nome());

        FichaDetalhes detalhes = fichas.buscarDetalhes(ficha.id());
        lblHp.setText("HP: " + detalhes.hpAtual() + "/" + detalhes.hpMax());
        lblDefesa.setText("Defesa: " + detalhes.defesa());
        lblNivel.setText("Nível: " + detalhes.nivel());
        txtAparencia.setText(detalhes.aparencia());
        txtPersonalidade.setText(detalhes.personalidade());
        txtHistoria.setText(detalhes.historia());
        txtAnotacoes.setText(detalhes.anotacoes());

        for (TextArea area : List.of(txtAparencia, txtPersonalidade, txtHistoria, txtAnotacoes)) {
            area.textProperty().addListener((obs, antigo, novo) -> atrasoSalvar.playFromStart());
        }
    }

    private void salvar() {
        if (ficha == null) {
            return;
        }
        atrasoSalvar.stop();
        fichas.salvarPagina2(ficha.id(), txtAparencia.getText(), txtPersonalidade.getText(),
                txtHistoria.getText(), txtAnotacoes.getText());
    }

    @FXML
    private void irParaPagina1() {
        salvar();
        VisualizarFichaController tela = Navegador.irPara(lblNome, "/vizualizar-ficha1.fxml");
        tela.configurar(ficha);
    }

    @FXML
    private void voltar() {
        salvar();
        Navegador.irPara(lblNome, "/sessao.fxml");
    }
}

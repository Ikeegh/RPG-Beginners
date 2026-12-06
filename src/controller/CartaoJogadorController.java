package controller;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import modelo.Ficha;
import modelo.Participante;
import modelo.Regras;
import util.Sessao;

public class CartaoJogadorController {

    @FXML private Button btnFicha, btnMenosHp, btnMaisHp, btnMenosDefesa, btnMaisDefesa, btnMenosNivel, btnMaisNivel, btnRemover;
    @FXML private Label lblPersonagem, lblHp, lblDefesa, lblNivel;

    private Participante participante;
    private VisualizarCampanhaController tela;
    private int hpAtual, defesa, nivel;

    public void configurar(Participante participante, boolean comoMestre, VisualizarCampanhaController tela) {
        this.participante = participante;
        this.tela = tela;
        Ficha ficha = participante.ficha();
        hpAtual = ficha.hpAtual();
        defesa = participante.defesa();
        nivel = participante.nivel();

        lblPersonagem.setText(ficha.nome() + " — " + participante.nomeJogador());
        atualizarTextos();

        //só o mestre altera os valores dos jogadores
        btnFicha.setDisable(ficha.donoId() != Sessao.getUsuario().id());
        for (Node no : new Node[]{btnMenosHp, btnMaisHp, btnMenosDefesa, btnMaisDefesa,
                btnMenosNivel, btnMaisNivel, btnRemover}) {
            mostrar(no, comoMestre);
        }
    }

    @FXML private void abrirFicha() { tela.abrirFicha(participante.ficha()); }
    @FXML private void diminuirHp() { mudarHp(-1); }
    @FXML private void aumentarHp() { mudarHp(1); }
    @FXML private void diminuirDefesa() { mudarDefesa(-1); }
    @FXML private void aumentarDefesa() { mudarDefesa(1); }
    @FXML private void diminuirNivel() { mudarNivel(-1); }
    @FXML private void aumentarNivel() { mudarNivel(1); }
    @FXML private void remover() { tela.removerJogador(participante); }

    private void mudarHp(int mudanca) {
        int novo = Math.max(0, Math.min(participante.ficha().hpMax(), hpAtual + mudanca));
        if (novo == hpAtual) {
            return;
        }
        tela.salvarHp(participante.ficha(), novo);
        hpAtual = novo;
        atualizarTextos();
    }

    private void mudarDefesa(int mudanca) {
        int novo = Math.max(0, defesa + mudanca);
        if (novo == defesa) {
            return;
        }
        tela.salvarDefesa(participante.ficha(), novo);
        defesa = novo;
        atualizarTextos();
    }

    private void mudarNivel(int mudanca) {
        int novo = Math.max(Regras.NIVEL_MINIMO, nivel + mudanca);
        if (novo == nivel) {
            return;
        }
        tela.salvarNivel(participante.ficha(), novo);
        nivel = novo;
        atualizarTextos();
    }

    private void atualizarTextos() {
        lblHp.setText("HP " + hpAtual + "/" + participante.ficha().hpMax());
        lblDefesa.setText("Defesa " + defesa);
        lblNivel.setText("Nível " + nivel);
    }

    private static void mostrar(Node no, boolean visivel) {
        no.setVisible(visivel);
        no.setManaged(visivel);
    }
}

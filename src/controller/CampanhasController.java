package controller;

import db.CampanhaRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import modelo.Campanha;
import util.Navegador;
import util.Sessao;
import javafx.scene.control.Label;
import javafx.stage.Popup;
import javafx.scene.Node;
import javafx.event.ActionEvent;

import java.io.IOException;
import java.util.List;

public class CampanhasController {

    @FXML private Label usuario;
    @FXML private VBox listaCards;

    private final CampanhaRepository campanhas = new CampanhaRepository();

    // true = Minhas Campanhas; false = Campanhas
    private boolean comoMestre = true;

    @FXML
    private void initialize() {
        usuario.setText(Sessao.getUsuario().nome());
        mostrarMinhas();
    }

    @FXML
    private void mostrarMinhas() {
        comoMestre = true;
        carregarCards();
    }

    @FXML
    private void mostrarComoJogador() {
        comoMestre = false;
        carregarCards();
    }

    private void carregarCards() {
        listaCards.getChildren().clear();
        long usuarioId = Sessao.getUsuario().id();
        List<Campanha> lista = comoMestre
                ? campanhas.listarComoMestre(usuarioId)
                : campanhas.listarComoJogador(usuarioId);

        if (lista.isEmpty()) {
            Label vazio = new Label(comoMestre
                    ? "Você ainda não criou nenhuma campanha."
                    : "Você ainda não participa de nenhuma campanha.");
            vazio.setStyle("-fx-text-fill: white;");
            listaCards.getChildren().add(vazio);
            return;
        }

        for (Campanha campanha : lista) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/cartao-campanha.fxml"));
                Region cartao = loader.load();
                cartao.setMinHeight(Region.USE_PREF_SIZE);

                CartaoCampanhaController controller = loader.getController();
                controller.configurar(campanha, comoMestre, this);
                listaCards.getChildren().add(cartao);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void abrirCampanha(Campanha campanha) {
        VisualizarCampanhaController tela = Navegador.irPara(usuario, "/visualizar-campanha.fxml");
        tela.configurar(campanha);
    }

    public void removerCampanha(Campanha campanha) {
        String mensagem = comoMestre
                ? "Excluir a campanha \"" + campanha.nome() + "\"? Os jogadores perdem o acesso. Isso não pode ser desfeito."
                : "Sair da campanha \"" + campanha.nome() + "\"?";

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION, mensagem, ButtonType.OK, ButtonType.CANCEL);
        if (confirmacao.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            if (comoMestre) {
                campanhas.excluir(campanha.id());
            } else {
                campanhas.sair(campanha.id(), Sessao.getUsuario().id());
            }
            carregarCards();
        }
    }

    @FXML
    private void irParaFichas() {
        Navegador.irPara(usuario, "/sessao.fxml");
    }

    @FXML
    private void deslogar() {
        Sessao.encerrar();
        Navegador.irPara(usuario, "/login.fxml");
    }

    @FXML
    private void criarCampanha() {
        Navegador.irPara(usuario, "/criar-campanha.fxml");
    }

    @FXML
    private void mostrarAjuda(ActionEvent event) {
        Label texto = new Label("As campanhas são onde você vai usar suas fichas para jogar." +
                "\nQuem criou a campanha é o mestre, quem entra na campanha com uma ficha é um jogador." +
                "\nMinhas Campanhas: gerencie as campanhas que você criou." +
                "\nCampanha: veja as campanhas das quais está participando como jogador." +
                "\n+Nova Campanha: crie uma nova campanha para você mestrar." +
                "\nJuntar-se: entre em uma campanha usando o código respectivo e uma de suas ficha.");
        texto.setStyle("-fx-background-color: #1a1a2e; -fx-text-fill: white; -fx-padding: 10;");

        Popup popup = new Popup();
        popup.getContent().add(texto);
        popup.setAutoHide(true);

        Node origem = (Node) event.getSource();
        var bounds = origem.localToScreen(origem.getBoundsInLocal());
        popup.show(origem.getScene().getWindow(), bounds.getMinX(), bounds.getMaxY());
    }

    @FXML
    private void juntarSe() {
        Navegador.irPara(usuario, "/inserir-codigo.fxml");
    }
}
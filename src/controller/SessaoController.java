package controller;

import db.FichaRepository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import modelo.Ficha;
import util.Navegador;
import util.Sessao;

import java.io.IOException;
import java.util.List;

public class SessaoController {

    @FXML private Label usuario;
    @FXML private VBox listaCards;

    private final FichaRepository fichas = new FichaRepository();

    @FXML
    private void initialize() {
        usuario.setText(Sessao.getUsuario().nome());
        mostrarFichas();
    }

    @FXML
    private void mostrarFichas() {
        listaCards.getChildren().clear();
        List<Ficha> lista = fichas.listarDoUsuario(Sessao.getUsuario().id());

        if (lista.isEmpty()) {
            Label vazio = new Label("Você ainda não tem fichas.");
            vazio.setStyle("-fx-text-fill: white;");
            listaCards.getChildren().add(vazio);
            return;
        }

        for (Ficha ficha : lista) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/cartao-ficha.fxml"));
                Region cartao = loader.load();
                cartao.setMinHeight(Region.USE_PREF_SIZE);
                CartaoFichaController controller = loader.getController();
                controller.configurar(ficha, this);
                listaCards.getChildren().add(cartao);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void editarFicha(Ficha ficha) {
        VisualizarFichaController tela = Navegador.irPara(usuario, "/vizualizar-ficha1.fxml");
        tela.configurar(ficha);
    }

    public void excluirFicha(Ficha ficha) {
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION,
                "Excluir a ficha \"" + ficha.nome() + "\"? Isso não pode ser desfeito.",
                ButtonType.OK, ButtonType.CANCEL);
        if (confirmacao.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            fichas.excluir(ficha.id());
            mostrarFichas();
        }
    }

    @FXML
    private void deslogar() {
        Sessao.encerrar();
        Navegador.irPara(usuario, "/login.fxml");
    }

    @FXML
    private void irParaCampanhas() {
        Navegador.irPara(usuario, "/campanhas.fxml");
    }

    @FXML
    private void criarFicha() {
        Navegador.irPara(usuario, "/criar-ficha.fxml");
    }

    @FXML
    private void mostrarAjuda(ActionEvent event) {
        Label texto = new Label("Uma ficha é o arquivo em que as informações de um personagem ficam." +
                "\nDepois de criada, uma ficha deve ser preenchida para que o jogador possa utilizá-la em uma campanha." +
                "\n+Nova Ficha: crie um novo personagem jogável do zero.");
        texto.setStyle("-fx-background-color: #FFA638; -fx-text-fill: black; -fx-padding: 10;");

        Popup popup = new Popup();
        popup.getContent().add(texto);
        popup.setAutoHide(true);

        Node origem = (Node) event.getSource();
        var bounds = origem.localToScreen(origem.getBoundsInLocal());
        popup.show(origem.getScene().getWindow(), bounds.getMinX(), bounds.getMaxY());
    }
}
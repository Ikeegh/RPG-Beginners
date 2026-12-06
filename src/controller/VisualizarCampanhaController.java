package controller;

import db.CampanhaRepository;
import db.FichaRepository;
import db.UsuarioRepository;
import db.RolagemRepository;
import db.AnotacaoRepository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.VBox;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextFormatter;
import javafx.stage.Popup;
import javafx.util.Duration;
import javafx.event.ActionEvent;
import javafx.animation.PauseTransition;
import javafx.scene.control.ScrollPane;
import modelo.Campanha;
import modelo.Ficha;
import modelo.Participante;
import modelo.Dado;
import modelo.Rolagem;
import modelo.Usuario;
import util.Navegador;
import util.Sessao;

import java.io.IOException;
import java.util.List;

public class VisualizarCampanhaController {

    private static final int TAMANHO_MAX_NOME = 40;
    private static final int LIMITE_HISTORICO = 30;

    @FXML private Label lblNomeCampanha, lblMestre;
    @FXML private Button btnCodigo, btnEditar;
    @FXML private VBox listaJogadores;
    @FXML private ComboBox<Dado> comboDado;
    @FXML private TextField campoBonus;
    @FXML private VBox listaRolagens;
    @FXML private ScrollPane painelJogadores;
    @FXML private TextArea campoAnotacoes;

    private final CampanhaRepository campanhas = new CampanhaRepository();
    private final FichaRepository fichas = new FichaRepository();
    private final UsuarioRepository usuarios = new UsuarioRepository();
    private final RolagemRepository rolagens = new RolagemRepository();
    private Timeline atualizador;
    private long ultimaRolagemId = 0;
    private final AnotacaoRepository anotacoes = new AnotacaoRepository();
    private final PauseTransition atrasoSalvarAnotacoes = new PauseTransition(Duration.millis(600));

    private Campanha campanha;
    private boolean comoMestre;

    @FXML
    private void initialize() {
        comboDado.getItems().setAll(Dado.todos());
        comboDado.getSelectionModel().selectLast();

        campoBonus.setTextFormatter(new TextFormatter<String>(
                mudanca -> mudanca.getControlNewText().matches("[+-]?\\d{0,3}") ? mudanca : null));
        atrasoSalvarAnotacoes.setOnFinished(e -> salvarAnotacoes());
    }

    public void configurar(Campanha campanha) {
        this.campanha = campanha;
        comoMestre = campanha.mestreId() == Sessao.getUsuario().id();

        String nomeMestre = usuarios.buscarPorId(campanha.mestreId()).map(Usuario::nome).orElse("?");
        lblMestre.setText("Mestre: " + nomeMestre);

        mostrar(btnCodigo, comoMestre);
        mostrar(btnEditar, comoMestre);

        atualizarCabecalho();
        carregarJogadores();
        carregarRolagens();
        iniciarAtualizacao();
        campoAnotacoes.setText(anotacoes.buscar(campanha.id(), Sessao.getUsuario().id()));
        campoAnotacoes.textProperty().addListener((obs, antigo, novo) -> atrasoSalvarAnotacoes.playFromStart());
    }

    private void atualizarCabecalho() {
        lblNomeCampanha.setText(campanha.nome());
        lblNomeCampanha.setTooltip(campanha.descricao().isBlank() ? null : new Tooltip(campanha.descricao()));
    }

    @FXML
    private void mostrarJogadores() {
        mostrarAba(false);
        carregarJogadores();
    }

    private void carregarJogadores() {
        listaJogadores.getChildren().clear();
        List<Participante> participantes = campanhas.listarParticipantes(campanha.id());

        if (participantes.isEmpty()) {
            Label vazio = new Label("Nenhum jogador entrou nessa campanha ainda.");
            vazio.setStyle("-fx-text-fill: white;");
            listaJogadores.getChildren().add(vazio);
            return;
        }
        for (Participante p : participantes) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/cartao-jogador.fxml"));
                Parent cartao = loader.load();
                CartaoJogadorController controller = loader.getController();
                controller.configurar(p, comoMestre, this);
                listaJogadores.getChildren().add(cartao);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void abrirFicha(Ficha ficha) {
        pararAtualizacao();
        salvarAnotacoes();
        VisualizarFichaController tela = Navegador.irPara(listaJogadores, "/vizualizar-ficha1.fxml");
        tela.configurar(ficha);
    }

    public void salvarHp(Ficha ficha, int hpAtual) {
        fichas.atualizarHp(ficha.id(), hpAtual);
    }

    public void salvarDefesa(Ficha ficha, int defesa) { fichas.atualizarDefesa(ficha.id(), defesa); }

    public void salvarNivel(Ficha ficha, int nivel) { fichas.atualizarNivel(ficha.id(), nivel); }

    public void removerJogador(Participante p) {
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION,
                "Remover " + p.nomeJogador() + " (" + p.ficha().nome() + ") da campanha?",
                ButtonType.OK, ButtonType.CANCEL);
        if (confirmacao.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            campanhas.sair(campanha.id(), p.ficha().donoId());
            carregarJogadores();
        }
    }

    // botões do cabeçalho

    @FXML
    private void mostrarCodigo() {
        ButtonType copiar = new ButtonType("Copiar", ButtonBar.ButtonData.LEFT);
        Alert alerta = new Alert(Alert.AlertType.INFORMATION,
                "Código de convite: " + campanha.codigo(), copiar, ButtonType.OK);
        alerta.setHeaderText(campanha.nome());
        if (alerta.showAndWait().orElse(ButtonType.OK) == copiar) {
            ClipboardContent conteudo = new ClipboardContent();
            conteudo.putString(campanha.codigo());
            Clipboard.getSystemClipboard().setContent(conteudo);
        }
    }

    @FXML
    private void editar() {
        TextField campoNome = new TextField(campanha.nome());
        TextArea campoDescricao = new TextArea(campanha.descricao());
        campoDescricao.setWrapText(true);
        campoDescricao.setPrefRowCount(4);

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Editar campanha");
        dialogo.getDialogPane().setContent(
                new VBox(8, new Label("Nome"), campoNome, new Label("Descrição"), campoDescricao));
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        if (dialogo.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        String nome = campoNome.getText().trim();
        if (nome.isEmpty() || nome.length() > TAMANHO_MAX_NOME) {
            new Alert(Alert.AlertType.WARNING,
                    "O nome é obrigatório e pode ter no máximo " + TAMANHO_MAX_NOME + " caracteres.").showAndWait();
            return;
        }
        String descricao = campoDescricao.getText().trim();
        campanhas.atualizar(campanha.id(), nome, descricao);
        campanha = new Campanha(campanha.id(), campanha.mestreId(), nome, descricao, campanha.codigo());
        atualizarCabecalho();
    }

    @FXML
    private void voltar() {
        pararAtualizacao();
        salvarAnotacoes();
        Navegador.irPara(lblNomeCampanha, "/campanhas.fxml");
    }

    private static void mostrar(Node no, boolean visivel) {
        no.setVisible(visivel);
        no.setManaged(visivel);
    }

    // dados

    @FXML
    private void rolar() {
        Dado dado = comboDado.getValue();
        if (dado == null) {
            new Alert(Alert.AlertType.WARNING, "Escolha um dado.").showAndWait();
            return;
        }
        int bonus = lerBonus();
        int resultado = dado.rolar();
        rolagens.registrar(campanha.id(), Sessao.getUsuario().id(), dado.getLados(), bonus, resultado);
        carregarRolagens();
    }

    private int lerBonus() {
        String texto = campoBonus.getText().trim();
        if (texto.isEmpty() || texto.equals("+") || texto.equals("-")) {
            return 0;
        }
        return Integer.parseInt(texto);
    }

    private void carregarRolagens() {
        List<Rolagem> novas = rolagens.listarApos(campanha.id(), ultimaRolagemId, LIMITE_HISTORICO);
        for (Rolagem r : novas) {
            listaRolagens.getChildren().add(0, criarEtiqueta(r));
            ultimaRolagemId = r.id();
        }
        while (listaRolagens.getChildren().size() > LIMITE_HISTORICO) {
            listaRolagens.getChildren().remove(listaRolagens.getChildren().size() - 1);
        }
    }

    private Label criarEtiqueta(Rolagem r) {
        String quem = r.usuarioId() == campanha.mestreId() ? r.nomeUsuario() + " (Mestre)" : r.nomeUsuario();
        String texto = quem + "\nd" + r.lados() + ": " + r.resultado();
        if (r.bonus() != 0) {
            texto += (r.bonus() > 0 ? " +" : " ") + r.bonus() + " = " + r.total();
        }
        Label etiqueta = new Label(texto);
        etiqueta.setWrapText(true);
        etiqueta.setMaxWidth(Double.MAX_VALUE);
        etiqueta.setStyle("-fx-background-color: rgba(255,255,255,0.15); -fx-text-fill: white; -fx-padding: 4;");
        return etiqueta;
    }

    private void iniciarAtualizacao() {
        atualizador = new Timeline(new KeyFrame(Duration.seconds(2), e -> carregarRolagens()));
        atualizador.setCycleCount(Animation.INDEFINITE);
        atualizador.play();
    }

    private void pararAtualizacao() {
        if (atualizador != null) {
            atualizador.stop();
        }
    }

    @FXML
    private void mostrarAjudaDados(ActionEvent event) {
        Label texto = new Label("Dados de RPG recebem seu nome a partir do número de faces que têm. d20 = (dado de 20 lados)." +
                "\nEscolha o dado e, se precisar, insira um bônus na caixa de texto ao lado (ex.: 0, +2, -5)." +
                "\nO bônus fica a critério do mestre e dos modificadores dos atributos." +
                "\nEx.: uma rolagem de briga usa o modificador de Luta do personagem como bônus." +
                "\nTodas as rolagens aparecem para o mestre e para os jogadores da campanha.");
        texto.setStyle("-fx-background-color: #ffffff; -fx-text-fill: black; -fx-padding: 10;");

        Popup popup = new Popup();
        popup.getContent().add(texto);
        popup.setAutoHide(true);

        Node origem = (Node) event.getSource();
        var bounds = origem.localToScreen(origem.getBoundsInLocal());
        popup.show(origem.getScene().getWindow(), bounds.getMinX(), bounds.getMaxY());
    }

    // anotações

    @FXML
    private void mostrarAnotacoes() {
        mostrarAba(true);
        campoAnotacoes.requestFocus();
    }

    private void mostrarAba(boolean abaAnotacoes) {
        mostrar(painelJogadores, !abaAnotacoes);
        mostrar(campoAnotacoes, abaAnotacoes);
    }

    // grava na hora (também cancela a gravação agendada)
    private void salvarAnotacoes() {
        atrasoSalvarAnotacoes.stop();
        anotacoes.salvar(campanha.id(), Sessao.getUsuario().id(), campoAnotacoes.getText());
    }
}
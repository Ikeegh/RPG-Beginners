package controller;

import db.FichaRepository;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Popup;
import javafx.util.Duration;
import modelo.Atributo;
import modelo.Ficha;
import modelo.FichaDetalhes;
import modelo.Pericia;
import modelo.Regras;
import util.Navegador;
import util.Sessao;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public class VisualizarFichaController {

    private static final int VALOR_MINIMO = 0;
    private int totalPontos = Regras.pontosTotais(Regras.NIVEL_MINIMO);

    @FXML private Label lblJogador, lblNome, lblPontosRestantes;
    @FXML private TextArea txtInventario;

    @FXML private TextField txtForca, txtDestreza, txtConstituicao, txtInteligencia, txtSabedoria, txtCarisma;
    @FXML private Button btnMenosForca, btnMenosDestreza, btnMenosConstituicao,
            btnMenosInteligencia, btnMenosSabedoria, btnMenosCarisma;
    @FXML private Button btnMaisForca, btnMaisDestreza, btnMaisConstituicao,
            btnMaisInteligencia, btnMaisSabedoria, btnMaisCarisma;
    @FXML private Text modForca, modDestreza, modConstituicao, modInteligencia, modSabedoria, modCarisma;

    @FXML private CheckBox chkLuta, chkAgilidade, chkDrama, chkAtletismo, chkPercepcao,
            chkAutoridade, chkIntuicao, chkResistencia, chkInvestigacao, chkPontaria;
    @FXML private Label totalLuta, totalAgilidade, totalDrama, totalAtletismo, totalPercepcao,
            totalAutoridade, totalIntuicao, totalResistencia, totalInvestigacao, totalPontaria;

    @FXML private Label lblHp, lblDefesa, lblNivel;

    private final FichaRepository fichas = new FichaRepository();
    private final Map<Atributo, TextField> campos = new EnumMap<>(Atributo.class);
    private final Map<Atributo, Text> mods = new EnumMap<>(Atributo.class);
    private final Map<Pericia, CheckBox> checks = new EnumMap<>(Pericia.class);
    private final Map<Pericia, Label> totais = new EnumMap<>(Pericia.class);

    private final PauseTransition atrasoSalvar = new PauseTransition(Duration.millis(600));

    private Ficha ficha;

    @FXML
    private void initialize() {
        ligar(Atributo.FORCA, txtForca, btnMenosForca, btnMaisForca, modForca);
        ligar(Atributo.DESTREZA, txtDestreza, btnMenosDestreza, btnMaisDestreza, modDestreza);
        ligar(Atributo.CONSTITUICAO, txtConstituicao, btnMenosConstituicao, btnMaisConstituicao, modConstituicao);
        ligar(Atributo.INTELIGENCIA, txtInteligencia, btnMenosInteligencia, btnMaisInteligencia, modInteligencia);
        ligar(Atributo.SABEDORIA, txtSabedoria, btnMenosSabedoria, btnMaisSabedoria, modSabedoria);
        ligar(Atributo.CARISMA, txtCarisma, btnMenosCarisma, btnMaisCarisma, modCarisma);

        ligar(Pericia.LUTA, chkLuta, totalLuta);
        ligar(Pericia.AGILIDADE, chkAgilidade, totalAgilidade);
        ligar(Pericia.DRAMA, chkDrama, totalDrama);
        ligar(Pericia.ATLETISMO, chkAtletismo, totalAtletismo);
        ligar(Pericia.PERCEPCAO, chkPercepcao, totalPercepcao);
        ligar(Pericia.AUTORIDADE, chkAutoridade, totalAutoridade);
        ligar(Pericia.INTUICAO, chkIntuicao, totalIntuicao);
        ligar(Pericia.RESISTENCIA, chkResistencia, totalResistencia);
        ligar(Pericia.INVESTIGACAO, chkInvestigacao, totalInvestigacao);
        ligar(Pericia.PONTARIA, chkPontaria, totalPontaria);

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
        totalPontos = Regras.pontosTotais(detalhes.nivel());
        for (Atributo a : Atributo.values()) {
            campos.get(a).setText(String.valueOf(detalhes.atributos().get(a)));
        }
        for (Pericia p : Pericia.values()) {
            checks.get(p).setSelected(detalhes.periciasTreinadas().contains(p));
        }
        txtInventario.setText(detalhes.inventario());
        atualizarTela();

        txtInventario.textProperty().addListener((obs, antigo, novo) -> atrasoSalvar.playFromStart());
    }

    private void ligar(Atributo atributo, TextField campo, Button menos, Button mais, Text mod) {
        campos.put(atributo, campo);
        mods.put(atributo, mod);
        campo.setText("0");
        campo.setEditable(false);
        menos.setOnAction(e -> alterarValor(atributo, -1));
        mais.setOnAction(e -> alterarValor(atributo, 1));
    }

    private void ligar(Pericia pericia, CheckBox check, Label total) {
        checks.put(pericia, check);
        totais.put(pericia, total);
        check.setOnAction(e -> {
            atualizarTela();
            salvar();
        });
    }

    private void alterarValor(Atributo atributo, int mudanca) {
        TextField campo = campos.get(atributo);
        int novoValor = valor(atributo) + mudanca;

        if (novoValor < VALOR_MINIMO) {
            return;
        }
        if (mudanca > 0 && calcularPontosUsados() >= totalPontos) {
            return;
        }

        campo.setText(String.valueOf(novoValor));
        atualizarTela();
        salvar();
    }

    private int valor(Atributo atributo) {
        return Integer.parseInt(campos.get(atributo).getText());
    }

    private int calcularPontosUsados() {
        int soma = 0;
        for (Atributo a : Atributo.values()) {
            soma += valor(a);
        }
        return soma;
    }

    private void atualizarTela() {
        lblPontosRestantes.setText("Pontos a distribuir: " + (totalPontos - calcularPontosUsados()));

        for (Atributo a : Atributo.values()) {
            mods.get(a).setText("Mod. " + formatar(Regras.modificador(valor(a))));
        }
        for (Pericia p : Pericia.values()) {
            int total = Regras.modificador(valor(p.atributo()))
                    + (checks.get(p).isSelected() ? Regras.BONUS_TREINADO : 0);
            totais.get(p).setText("Total: " + formatar(total));
        }
    }

    private static String formatar(int numero) {
        return numero > 0 ? "+" + numero : String.valueOf(numero);
    }

    private void salvar() {
        if (ficha == null) {
            return;
        }
        atrasoSalvar.stop();

        Map<Atributo, Integer> atributos = new EnumMap<>(Atributo.class);
        for (Atributo a : Atributo.values()) {
            atributos.put(a, valor(a));
        }
        Set<Pericia> treinadas = EnumSet.noneOf(Pericia.class);
        for (Pericia p : Pericia.values()) {
            if (checks.get(p).isSelected()) {
                treinadas.add(p);
            }
        }
        fichas.salvarPagina1(ficha.id(), atributos, treinadas, txtInventario.getText());
    }

    @FXML
    private void irParaPagina2() {
        salvar();
        VisualizarFicha2Controller tela = Navegador.irPara(lblNome, "/vizualizar-ficha2.fxml");
        tela.configurar(ficha);
    }

    @FXML
    private void voltar() {
        salvar();
        Navegador.irPara(lblNome, "/sessao.fxml");
    }

    @FXML
    private void editar() {
        TextField campoNome = new TextField(ficha.nome());
        TextArea campoDescricao = new TextArea(ficha.descricao());
        campoDescricao.setWrapText(true);
        campoDescricao.setPrefRowCount(4);

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Editar ficha");
        dialogo.getDialogPane().setContent(
                new VBox(8, new Label("Nome"), campoNome, new Label("Descrição"), campoDescricao));
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        if (dialogo.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        String nome = campoNome.getText().trim();
        if (nome.isEmpty() || nome.length() > 30) {
            new Alert(Alert.AlertType.WARNING,
                    "O nome é obrigatório e pode ter no máximo " + 30 + " caracteres.").showAndWait();
            return;
        }
        String descricao = campoDescricao.getText().trim();
        fichas.atualizar(ficha.id(), nome, descricao);
        ficha = new Ficha(ficha.id(), ficha.donoId(), nome, descricao, ficha.hpAtual(), ficha.hpMax());
        atualizarTela();
    }

    // A TELA DAS 1000 (MIL) AJUDAS

    @FXML
    private void mostrarAjudaAtributos(ActionEvent event) {
        Label texto = new Label("Gaste seus pontos a distribuir para aumentar o valor dos seus atributos." +
                "\nOs atributos são as características do seu personagem." +
                "\nCada atributo tem um modificador que depende de quantos pontos foram investidos nele." +
                "\nOs modificadores vão servir como bônus e desvantagens em rolamentos." +
                "\nForça: Capacidade física do seu personagem, para levantar e empurrar objetos, etc." +
                "\nDestreza: Agilidade, manuseio e furtividade do seu personagem." +
                "\nConstituição: Resistência física e imunológica do seu personagem." +
                "\nInteligência: Capacidade lógica e astúcia do seu personagem." +
                "\nSabedoria: Intuição e orientação, a consciência do seu personagem." +
                "\nCarisma: Facilidade de influenciar e convencer, lábia do seu personagem.");
        texto.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: black; -fx-padding: 10;");

        Popup popup = new Popup();
        popup.getContent().add(texto);
        popup.setAutoHide(true);

        Node origem = (Node) event.getSource();
        var bounds = origem.localToScreen(origem.getBoundsInLocal());
        popup.show(origem.getScene().getWindow(), bounds.getMinX(), bounds.getMaxY());
    }

    @FXML
    private void mostrarAjudaPericias(ActionEvent event) {
        Label texto = new Label("As perícias são especializações dos seus atributos." +
                "\nElas recebem o modificador de seu atributo correspondente." +
                "\nVocê também pode marcar a caixa da perícia para definir-la como treinada." +
                "\nSe uma perícia for treinada, ela recebe +2 automaticamente." +
                "\nTreinar perícias e como aplicar-las fica a critério do mestre.");
        texto.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: black; -fx-padding: 10;");

        Popup popup = new Popup();
        popup.getContent().add(texto);
        popup.setAutoHide(true);

        Node origem = (Node) event.getSource();
        var bounds = origem.localToScreen(origem.getBoundsInLocal());
        popup.show(origem.getScene().getWindow(), bounds.getMinX(), bounds.getMaxY());
    }

    @FXML
    private void mostrarAjudaLuta(ActionEvent event) {
        Label texto = new Label("Luta mede a capacidade do personagem de brigar." +
                "\nQuanto maior o valor do bônus, mais chances o jogador tem de acertar ataques em oponentes.");
        texto.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: black; -fx-padding: 10;");

        Popup popup = new Popup();
        popup.getContent().add(texto);
        popup.setAutoHide(true);

        Node origem = (Node) event.getSource();
        var bounds = origem.localToScreen(origem.getBoundsInLocal());
        popup.show(origem.getScene().getWindow(), bounds.getMinX(), bounds.getMaxY());
    }

    @FXML
    private void mostrarAjudaAgilidade(ActionEvent event) {
        Label texto = new Label("Agilidade mede a capacidade do personagem de se mover rapidamente," +
                "\nisso inclui movimentos físicos, reações/reflexos e outras capacidades que dependem" +
                "\nde coordenação em um contexto rápido. Ex: Velocidade de corrida, esquivas, coordenação motora, etc.");
        texto.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: black; -fx-padding: 10;");

        Popup popup = new Popup();
        popup.getContent().add(texto);
        popup.setAutoHide(true);

        Node origem = (Node) event.getSource();
        var bounds = origem.localToScreen(origem.getBoundsInLocal());
        popup.show(origem.getScene().getWindow(), bounds.getMinX(), bounds.getMaxY());
    }

    @FXML
    private void mostrarAjudaDrama(ActionEvent event) {
        Label texto = new Label("Drama mede a capacidade do personagem de fingir, enganar e atuar." +
                "\nO bônus é usado principalmente em situações em que o jogador escolhe mentir ou se" +
                "\npassar por outra pessoa.");
        texto.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: black; -fx-padding: 10;");

        Popup popup = new Popup();
        popup.getContent().add(texto);
        popup.setAutoHide(true);

        Node origem = (Node) event.getSource();
        var bounds = origem.localToScreen(origem.getBoundsInLocal());
        popup.show(origem.getScene().getWindow(), bounds.getMinX(), bounds.getMaxY());
    }

    @FXML
    private void mostrarAjudaAtletismo(ActionEvent event) {
        Label texto = new Label("Atletismo mede a capacidade do personagem em todos os testes físicos." +
                "\nEntre esses: fôlego, escalada, natação, levantamento de peso, etc.");
        texto.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: black; -fx-padding: 10;");

        Popup popup = new Popup();
        popup.getContent().add(texto);
        popup.setAutoHide(true);

        Node origem = (Node) event.getSource();
        var bounds = origem.localToScreen(origem.getBoundsInLocal());
        popup.show(origem.getScene().getWindow(), bounds.getMinX(), bounds.getMaxY());
    }

    @FXML
    private void mostrarAjudaPercepcao(ActionEvent event) {
        Label texto = new Label("Percepção mede a capacidade do personagem de notar detalhes, mudanças," +
                "\nou outras diferenças sutis em um contexto. Exemplos incluem: Perceber movimentos usando" +
                "\na visão periférica, detectar diferenças em um ambiente, discernir detalhes específicos" +
                "\nde um objeto à distância, etc. ");
        texto.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: black; -fx-padding: 10;");

        Popup popup = new Popup();
        popup.getContent().add(texto);
        popup.setAutoHide(true);

        Node origem = (Node) event.getSource();
        var bounds = origem.localToScreen(origem.getBoundsInLocal());
        popup.show(origem.getScene().getWindow(), bounds.getMinX(), bounds.getMaxY());
    }

    @FXML
    private void mostrarAjudaAutoridade(ActionEvent event) {
        Label texto = new Label("Autoridade mede a capacidade do personagem de se mostrar importante para" +
                "\noutras pessoas. Ela pode ser usada para dar ordens, convencer, intimidar, entre outros.");
        texto.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: black; -fx-padding: 10;");

        Popup popup = new Popup();
        popup.getContent().add(texto);
        popup.setAutoHide(true);

        Node origem = (Node) event.getSource();
        var bounds = origem.localToScreen(origem.getBoundsInLocal());
        popup.show(origem.getScene().getWindow(), bounds.getMinX(), bounds.getMaxY());
    }

    @FXML
    private void mostrarAjudaIntuicao(ActionEvent event) {
        Label texto = new Label("Intuição mede a capacidade do personagem de formar conclusões de forma" +
                "\ninstintiva. Quanto melhor a intuição de um personagem, maior a chance dele fazer" +
                "\nadivinhações corretas. Pode ser usado para detectar mentiras, se direcionar, etc.");
        texto.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: black; -fx-padding: 10;");

        Popup popup = new Popup();
        popup.getContent().add(texto);
        popup.setAutoHide(true);

        Node origem = (Node) event.getSource();
        var bounds = origem.localToScreen(origem.getBoundsInLocal());
        popup.show(origem.getScene().getWindow(), bounds.getMinX(), bounds.getMaxY());
    }

    @FXML
    private void mostrarAjudaResistencia(ActionEvent event) {
        Label texto = new Label("Resistência mede a capacidade do personagem de lidar com impactos" +
                "\nfísicos e imunológicos. Isso inclui tentar manter-se acordado, resistir a" +
                "\nataques fortes, efeitos de substâncias, entre outros.");
        texto.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: black; -fx-padding: 10;");

        Popup popup = new Popup();
        popup.getContent().add(texto);
        popup.setAutoHide(true);

        Node origem = (Node) event.getSource();
        var bounds = origem.localToScreen(origem.getBoundsInLocal());
        popup.show(origem.getScene().getWindow(), bounds.getMinX(), bounds.getMaxY());
    }

    @FXML
    private void mostrarAjudaInvestigacao(ActionEvent event) {
        Label texto = new Label("Investigação mede a capacidade do personagem de fazer descobertas" +
                "\na partir de pistas. Isso inclui examinar ambientes, deduzir fatos a partir" +
                "\nde informações, procurar novas pistas, entre outros.");
        texto.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: black; -fx-padding: 10;");

        Popup popup = new Popup();
        popup.getContent().add(texto);
        popup.setAutoHide(true);

        Node origem = (Node) event.getSource();
        var bounds = origem.localToScreen(origem.getBoundsInLocal());
        popup.show(origem.getScene().getWindow(), bounds.getMinX(), bounds.getMaxY());
    }

    @FXML
    private void mostrarAjudaPontaria(ActionEvent event) {
        Label texto = new Label("Pontaria mede a capacidade do personagem de mirar à distância. Vale não" +
                "\nsó para armas, mas para qualquer coisa que o personagem conseguir arremessar.");
        texto.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: black; -fx-padding: 10;");

        Popup popup = new Popup();
        popup.getContent().add(texto);
        popup.setAutoHide(true);

        Node origem = (Node) event.getSource();
        var bounds = origem.localToScreen(origem.getBoundsInLocal());
        popup.show(origem.getScene().getWindow(), bounds.getMinX(), bounds.getMaxY());
    }
}

package controller;
import db.UsuarioRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import modelo.Usuario;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import util.Navegador;
import util.Sessao;

import java.io.IOException;

import java.util.Optional;

public class LoginController {

    @FXML private TextField usuario;
    @FXML private PasswordField senha;

    private final UsuarioRepository usuarios = new UsuarioRepository();

    @FXML
    private void confirmarLogin() {
        String nome = usuario.getText().trim();
        String senhaDigitada = senha.getText();

        if (nome.isEmpty() || senhaDigitada.isEmpty()) {
            aviso("Preencha usuário e senha.");
            return;
        }

        Optional<Usuario> resultado = usuarios.autenticar(nome, senhaDigitada);
        if (resultado.isEmpty()) {
            aviso("Usuário ou senha incorretos.");
            return;
        }

        Sessao.entrar(resultado.get());
        Navegador.irPara(usuario, "/sessao.fxml");
    }

    private void aviso(String mensagem) {
        new Alert(Alert.AlertType.WARNING, mensagem).showAndWait();
    }

    @FXML
    private void abrirRegistro() {
        try {
            Parent raiz = FXMLLoader.load(getClass().getResource("/registro.fxml"));
            usuario.getScene().setRoot(raiz);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    private void abrirSessao() {
        try {
            Parent raiz = FXMLLoader.load(getClass().getResource("/sessao.fxml"));
            usuario.getScene().setRoot(raiz);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}

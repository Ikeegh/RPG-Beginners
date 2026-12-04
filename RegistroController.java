package controller;
import db.UsuarioRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class RegistroController {

    @FXML private TextField usuarioRegistro;
    @FXML private PasswordField senhaRegistro;

    private final UsuarioRepository usuarios = new UsuarioRepository();

    @FXML
    private void confirmarRegistro() {
        String nome = usuarioRegistro.getText().trim();
        String senha = senhaRegistro.getText();

        if (nome.length() < 3) {
            aviso(Alert.AlertType.WARNING, "O nome de usuário precisa ter pelo menos 3 caracteres.");
            return;
        }
        if (senha.length() < 4) {
            aviso(Alert.AlertType.WARNING, "A senha precisa ter pelo menos 4 caracteres.");
            return;
        }

        try {
            usuarios.criar(nome, senha);
        } catch (IllegalArgumentException e) {
            aviso(Alert.AlertType.WARNING, e.getMessage()); // "Esse nome de usuário já existe."
            return;
        }

        aviso(Alert.AlertType.INFORMATION, "Conta criada! Agora é só fazer login.");
        abrirLogin();
    }

    @FXML
    private void abrirLogin() {
        try {
            Parent raiz = FXMLLoader.load(getClass().getResource("/login.fxml"));
            usuarioRegistro.getScene().setRoot(raiz);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void aviso(Alert.AlertType tipo, String mensagem) {
        new Alert(tipo, mensagem).showAndWait();
    }
}

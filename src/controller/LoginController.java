package controller;
import db.UsuarioRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import modelo.Usuario;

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

        System.out.println("Logado: " + resultado.get());
    }

    private void aviso(String mensagem) {
        new Alert(Alert.AlertType.WARNING, mensagem).showAndWait();
    }
}
package model;

import java.util.ArrayList;

public class Login {

    private String usuario;
    private String senha;
    private ArrayList<Login> logins = new ArrayList<>();

    public String getUsuario() {
        return usuario;
    }

    public String getSenha() {
        return senha;
    }

    public ArrayList<Login> getLogins() {
        return logins;
    }

    public void setUsuario(String nome) throws DadosInvalidoException {
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidoException("Este campo não pode ser vazio");
        } else {
            this.usuario = nome;
        }
    }

    public void setSenha(String senha) throws DadosInvalidoException {
        if (senha == null || senha.isBlank()) {
            throw new DadosInvalidoException("Este campo não pode ser vazio");
        } else {
            this.senha = senha;

        }
    }

    public Login(String Usuario, String senha) throws DadosInvalidoException {
        setUsuario(Usuario);
        setSenha(senha);
    }

    public boolean cadastrarUsuario(String usuario, String senha)  throws DadosInvalidoException{
        Login newUser = new Login(usuario, senha);
        return logins.add(newUser);
    }

    public boolean validarLogin(String usuario, String senha) throws DadosInvalidoException{
        boolean validarLogin = false;
        if(procurarLogin(usuario, senha) != null){
            validarLogin = true;
        }
        return validarLogin;
    }

    public Login procurarLogin(String usuario, String senha) {
        for (Login u : logins) {
            if (u.getUsuario() == usuario && u.getSenha() == senha) {
                return u;
            }
        }
        return null;
    }

}

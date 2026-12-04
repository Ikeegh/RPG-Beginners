package model;
public class Campanha {
    private String nome;
    private String descricao;

    public Campanha(String nome, String descricao){
        this.nome = nome;
        this.descricao = descricao;
    }

    public String getNome(){
        return nome;
    }
    public String getDescricao(){
        return descricao;
    }

    public void editar(){
        //[INSIRA NOME]
        //[INSIRA DESCRICAO]
        this.nome = nome;
        this.descricao = descricao;
    }

    public String visualizar(){
        String visualizacao = " ";
        visualizacao += "nome: " + nome + "\ndescrição" + descricao;
        return visualizacao;
    }
}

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
    public String getdescricao(){
        return descricao;
    }
}

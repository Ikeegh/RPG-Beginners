package model;
import java.util.ArrayList;

public class Ficha {

    private String nome;
    private int nivel;
    private double hp;
    private int forca;
    private int destreza;
    private int constituicao;
    private int inteligencia;
    private int sabedoria;
    private int carisma;

    private int agilidade;
    private int atuacao;
    private int atletismo;
    private int percepcao;
    private int autoridade;
    private int intuicao;
    private int resistencia;
    private int investigacao;
    private int pontaria;
    private int luta;

    private String aparencia;
    private String personalidade;
    private String historia;
    private ArrayList<String> anotacoes = new ArrayList<>();

    public Ficha(String nome, int nivel) throws DadosInvalidoException {
        setNome(nome);
        setNivel(nivel);
    }

    public String getNome() {
        return nome;
    }

    public int getNivel() {
        return nivel;
    }

    public double getHP() {
        return hp;
    }

    public int getForca() {
        return forca;
    }

    public int getDestreza() {
        return destreza;
    }

    public int getConstituicao() {
        return constituicao;
    }

    public int getInteligencia() {
        return inteligencia;
    }

    public int getSabedoria() {
        return sabedoria;
    }

    public int getCarisma() {
        return carisma;
    }

    public int getLuta() {
        int forca = getForca();
        if (forca == 1) {
            return forca - 5;
        }
        if (forca == 2 || forca == 3) {
            return forca - 4;
        }
        if (forca == 4 || forca == 5) {
            return forca - 3;
        }
        if (forca == 6 || forca == 7) {
            return forca - 2;
        }
        if (forca == 8 || forca == 9) {
            return forca - 1;
        }
        if (forca == 10 || forca == 11) {
            return 0;
        }
        if (forca == 12 || forca == 13) {
            return forca + 1;
        }
        if (forca == 14 || forca == 15) {
            return forca + 2;
        } else {
            return forca = 20;
        }

    }

    public int getAgilidade() {
        return agilidade;
    }

    public int getAtuacaoo() {
        return atuacao;
    }

    public int getAtletismo() {
        return atletismo;
    }

    public int getPercepcao() {
        return percepcao;
    }

    public int getAutoridade() {
        return autoridade;
    }

    public int getIntuicao() {
        return intuicao;
    }

    public int getResistencia() {
        return resistencia;
    }

    public int getInvestigacao() {
        return investigacao;
    }

    public int getPontaria() {
        return pontaria;
    }

    public String getAparencia() {
        return aparencia;
    }

    public String getPersonalidade() {
        return personalidade;
    }

    public String getHistoria() {
        return historia;
    }

    public ArrayList<String> getAnotacoes() {
        return anotacoes;
    }

    public void setNome(String nome) throws DadosInvalidoException {
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidoException("Este campo não pode ser vazio");
        } else {
            this.nome = nome;
        }
    }

    public void setHP(int hp) throws DadosInvalidoException {
        if (hp < 0 || hp > 10) {
            throw new DadosInvalidoException("HP deve estar entre 0 e 10");
        }
        this.hp = hp;
    }

    public void setForca(int forca) throws DadosInvalidoException {
        if (forca < 0 || forca > 10) {
            throw new DadosInvalidoException("Força deve estar entre 0 e 10");
        }
        this.forca = forca;
    }

    public void setDestreza(int destreza) throws DadosInvalidoException {
        if (forca < 0 || destreza > 10) {
            throw new DadosInvalidoException("Destreza deve estar entre 0 e 10");
        }
        this.destreza = destreza;
    }

    public void setConstituicao(int constituicao) throws DadosInvalidoException {
        if (constituicao < 0 || constituicao > 10) {
            throw new DadosInvalidoException("Destreza deve estar entre 0 e 10");
        }
        this.constituicao = constituicao;
    }

    public void setInteligencia(int inteligencia) throws DadosInvalidoException {
        if (inteligencia < 0 || inteligencia > 10) {
            throw new DadosInvalidoException("Inteligencia deve estar entre 0 e 10");
        }
        this.inteligencia = inteligencia;
    }

    public void setSabedoria(int sabedoria) throws DadosInvalidoException {
        if (sabedoria < 0 || sabedoria > 10) {
            throw new DadosInvalidoException("Sabedoria deve estar entre 0 e 10");
        }
        this.sabedoria = sabedoria;
    }

    public void setCarisma(int carisma) throws DadosInvalidoException {
        if (carisma < 0 || carisma > 10) {
            throw new DadosInvalidoException("Carisma deve estar entre 0 e 10");
        }
        this.carisma = carisma;
    }

    public void setNivel(int nivel) throws DadosInvalidoException {
        //Laura tinha me explicado como o nível iria subir, mas acabei esquecendo o que ela me disse :/
    }

    public void editarAtributos(int hp, int forca, int destreza, int constituicao, int inteligencia,
            int sabedoria, int carisma) throws DadosInvalidoException {
        setHP(hp);
        setForca(forca);
        setDestreza(destreza);
        setConstituicao(constituicao);
        setInteligencia(inteligencia);
        setSabedoria(sabedoria);
        setCarisma(carisma);

    }

    public void descreverAparencia(String aparencia) {
        this.aparencia = aparencia;
    }

    public void descreverPersonalidade(String personalidade) {
        this.personalidade = personalidade;
    }

    public void descreverHistoria(String texto) {
        this.historia = texto;
    }

    public void anotar(String nota) {
        anotacoes.add(nota);
    }

}

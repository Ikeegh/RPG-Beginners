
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
        return calcularBonus(forca);
    }
    public int getAgilidade() {
        return calcularBonus(destreza);
    }

    public int getAtuacao() {
        return calcularBonus(carisma);
    }

    public int getAtletismo() {
        return calcularBonus(forca);
    }

    public int getPercepcao() {
        return calcularBonus(sabedoria);
    }

    public int getAutoridade() {
        return calcularBonus(carisma);
    }

    public int getIntuicao() {
        return calcularBonus(sabedoria);
    }

    public int getResistencia() {
        return calcularBonus(constituicao);
    }

    public int getInvestigacao() {
        return calcularBonus(inteligencia);
    }

    public int getPontaria() {
        return calcularBonus(destreza);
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
        if (hp < 0) {
            throw new DadosInvalidoException("Valores negativos não são aceitos");
        }
        this.hp = hp;
    }

    public void setForca(int forca) throws DadosInvalidoException {
        if (forca < 0) {
            throw new DadosInvalidoException("Valores negativos não são aceitos");
        }
        this.forca = forca;
    }

    public void setDestreza(int destreza) throws DadosInvalidoException {
        if (destreza < 0) {
            throw new DadosInvalidoException("Valores negativos não são aceitos");
        }
        this.destreza = destreza;
    }

    public void setConstituicao(int constituicao) throws DadosInvalidoException {
        if (constituicao < 0) {
            throw new DadosInvalidoException("Valores negativos não são aceitos");
        }
        this.constituicao = constituicao;
    }

    public void setInteligencia(int inteligencia) throws DadosInvalidoException {
        if (inteligencia < 0) {
            throw new DadosInvalidoException("Valores negativos não são aceitos");
        }
        this.inteligencia = inteligencia;
    }

    public void setSabedoria(int sabedoria) throws DadosInvalidoException {
        if (sabedoria < 0) {
            throw new DadosInvalidoException("Valores negativos não são aceitos");
        }
        this.sabedoria = sabedoria;
    }

    public void setCarisma(int carisma) throws DadosInvalidoException {
        if (carisma < 0) {
            throw new DadosInvalidoException("Valores negativos não são aceitos");
        }
        this.carisma = carisma;
    }

    public void setNivel(int nivel) throws DadosInvalidoException {
         if (nivel < 0) {
            throw new DadosInvalidoException("Valores negativos não são aceitos");
        }
        this.nivel = nivel;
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

    private int calcularBonus(int valor) {
        if (valor <= 1) {
            return -5;
        }
        if (valor <= 3) {
            return -4;
        }
        if (valor <= 5) {
            return -3;
        }
        if (valor <= 7) {
            return -2;
        }
        if (valor <= 9) {
            return -1;
        }
        if (valor <= 11) {
            return 0;
        }
        if (valor <= 13) {
            return 1;
        }
        if (valor <= 15) {
            return 2;
        }
        return 3; 
    }
}

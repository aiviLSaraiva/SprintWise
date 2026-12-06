package modelo;

public class Extracurricular extends Componente {

    private String descricao;

    public Extracurricular(String nome, String descricao) {
        super(nome);
        this.descricao = descricao;
    }

    public String getDescricao() {
        return this.descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}

package modelo;

public class Extracurricular extends Componente {
    private static final long serialVersionUID = 1L;
    private String descricao;

    public Extracurricular(String nome, String descricao) {
        super(nome);
        this.descricao = descricao == null ? "" : descricao;
    }


    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao == null ? "" : descricao; }

    @Override
    public String toString() { return getNome(); }
}

package modelo;

public abstract class Atividade implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private String titulo;
    private String descricao;

    public Atividade(String titulo, String descricao){
        this.titulo = titulo;
        this.descricao = descricao;
    }
    public String getTitulo() {
        return titulo;
    }
    public String getDescricao() {
        return descricao;
    }
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

}

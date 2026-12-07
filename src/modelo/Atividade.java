package modelo;

public abstract class Atividade implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private String titulo;
    private String descricao;
    private Componente componente;

    public Atividade(String titulo, String descricao) {
        this(titulo, descricao, null);
    }

    public Atividade(String titulo, String descricao, Componente componente) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.componente = componente;
    }


    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public Componente getComponente() { return componente; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
}

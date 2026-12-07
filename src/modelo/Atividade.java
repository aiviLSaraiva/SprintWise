package modelo;

// Representa uma atividade acadêmica genérica. É abstrata porque serve de base para tipos mais específicos, como tarefas, projetos e eventos.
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

    // Retorna o título da atividade.

    public String getTitulo() { return titulo; }
    // Retorna a descrição da atividade.
    public String getDescricao() { return descricao; }
    // Retorna o componente ao qual a atividade está vinculada.
    public Componente getComponente() { return componente; }
    // Atualiza o título da atividade.
    public void setTitulo(String titulo) { this.titulo = titulo; }
    // Atualiza a descrição da atividade.
    public void setDescricao(String descricao) { this.descricao = descricao; }
}

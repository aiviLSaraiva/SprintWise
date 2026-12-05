package modelo;

public abstract class Atividade {

    private String titulo;
    private String descricao;
    private Componente componente;

    public Atividade(String titulo, String descricao, Componente componente) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.componente = componente;
    }

    public String getTitulo() {
        return this.titulo;
    }

    public String getDescricao() {
        return this.descricao;
    }

    public Componente getComponente() {
        return this.componente;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}


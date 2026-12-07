package modelo;

public class Disciplina extends Componente {
    private static final long serialVersionUID = 1L;
    private String professor;
    private String codigo;

    public Disciplina(String nome, String professor, String codigo) {
        super(nome);
        this.professor = professor;
        this.codigo = codigo;
    }


    public String getProfessor() { return professor; }
    public String getCodigo() { return codigo; }
    public void setProfessor(String professor) { this.professor = professor; }


    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) throw new IllegalArgumentException("O código não pode ser vazio.");
        this.codigo = codigo;
    }

    @Override
    public String toString() { return getNome() + " (" + codigo + ")"; }
}

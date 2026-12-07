package modelo;

// Representa uma disciplina do curso. Como herda de Componente, também pode reunir atividades acadêmicas.
public class Disciplina extends Componente {
    private static final long serialVersionUID = 1L;
    private String professor;
    private String codigo;

    public Disciplina(String nome, String professor, String codigo) {
        super(nome);
        this.professor = professor;
        this.codigo = codigo;
    }

    // Retorna o nome do professor.

    public String getProfessor() { return professor; }
    // Retorna o código da disciplina.
    public String getCodigo() { return codigo; }
    // Atualiza o professor da disciplina.
    public void setProfessor(String professor) { this.professor = professor; }

    // Atualiza o código depois de verificar se ele não está vazio.

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) throw new IllegalArgumentException("O código não pode ser vazio.");
        this.codigo = codigo;
    }

    @Override
    // Define como a disciplina será apresentada em componentes que exibem objetos como texto.
    public String toString() { return getNome() + " (" + codigo + ")"; }
}

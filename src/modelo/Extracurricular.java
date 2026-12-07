package modelo;

// Representa uma atividade extracurricular, como pesquisa ou iniciação científica. Também funciona como componente para agrupar atividades.
public class Extracurricular extends Componente {
    private static final long serialVersionUID = 1L;
    private String descricao;

    public Extracurricular(String nome, String descricao) {
        super(nome);
        this.descricao = descricao == null ? "" : descricao;
    }

    // Retorna a descrição da atividade extracurricular.

    public String getDescricao() { return descricao; }
    // Atualiza a descrição, substituindo null por texto vazio.
    public void setDescricao(String descricao) { this.descricao = descricao == null ? "" : descricao; }

    @Override
    // Retorna o nome para exibição.
    public String toString() { return getNome(); }
}

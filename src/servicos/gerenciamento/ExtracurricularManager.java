package gerenciamento;

import java.util.ArrayList;
import java.util.List;
import modelo.Extracurricular;

// Centraliza o cadastro, a busca, a edição, a listagem e a remoção de atividades extracurriculares.
public class ExtracurricularManager {
    private final List<Extracurricular> atividades;

    public ExtracurricularManager(List<Extracurricular> atividades) {
        if (atividades == null) throw new IllegalArgumentException("A lista não pode ser nula.");
        this.atividades = atividades;
    }

    // Valida e cadastra uma atividade, impedindo nomes repetidos.

    public void cadastrar(Extracurricular atividade) {
        if (atividade == null) throw new IllegalArgumentException("A atividade não pode ser nula.");
        validarNome(atividade.getNome());
        if (buscarSemErro(atividade.getNome()) != null) throw new IllegalArgumentException("Já existe uma atividade com esse nome.");
        atividades.add(atividade);
    }

    // Procura uma atividade pelo nome e informa quando ela não existe.

    public Extracurricular buscar(String nome) {
        Extracurricular encontrada = buscarSemErro(nome);
        if (encontrada == null) throw new IllegalArgumentException("Atividade extracurricular não encontrada.");
        return encontrada;
    }

    // Atualiza nome e descrição de uma atividade cadastrada.

    public void editar(Extracurricular atividade, String nome, String descricao) {
        if (!atividades.contains(atividade)) throw new IllegalArgumentException("Atividade extracurricular não encontrada.");
        validarNome(nome);
        Extracurricular outra = buscarSemErro(nome);
        if (outra != null && outra != atividade) throw new IllegalArgumentException("Já existe uma atividade com esse nome.");
        atividade.setNome(nome);
        atividade.setDescricao(descricao);
    }

    // Remove a atividade somente quando ela não possui outras atividades vinculadas.

    public void remover(Extracurricular atividade) {
        if (!atividades.contains(atividade)) throw new IllegalArgumentException("Atividade extracurricular não encontrada.");
        if (!atividade.getAtividades().isEmpty()) throw new IllegalArgumentException("Remova as atividades vinculadas antes de excluir.");
        atividades.remove(atividade);
    }

    // Retorna uma cópia da lista de atividades.

    public List<Extracurricular> listar() { return List.copyOf(atividades); }

    // Procura pelo nome e retorna null quando não encontra, sem lançar exceção.

    private Extracurricular buscarSemErro(String nome) {
        if (nome == null) return null;
        for (Extracurricular atual : atividades) if (atual.getNome().equalsIgnoreCase(nome)) return atual;
        return null;
    }

    // Verifica se o nome foi preenchido.

    private void validarNome(String nome) {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("O nome não pode ser vazio.");
    }
}

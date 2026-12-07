package gerenciamento;

import java.util.List;
import modelo.Disciplina;

// Centraliza as operações de cadastro, edição, busca, listagem e remoção de disciplinas.
public class DisciplinaManager {
    private final List<Disciplina> disciplinas;

    public DisciplinaManager(List<Disciplina> disciplinas) {
        if (disciplinas == null) throw new IllegalArgumentException("A lista de disciplinas não pode ser nula.");
        this.disciplinas = disciplinas;
    }

    // Valida e adiciona uma disciplina, impedindo código duplicado.

    public void cadastrar(Disciplina disciplina) {
        if (disciplina == null) throw new IllegalArgumentException("A disciplina não pode ser nula.");
        validar(disciplina.getNome(), disciplina.getProfessor(), disciplina.getCodigo());
        for (Disciplina atual : disciplinas) {
            if (atual.getCodigo().equalsIgnoreCase(disciplina.getCodigo())) {
                throw new IllegalArgumentException("Já existe uma disciplina com esse código.");
            }
        }
        disciplinas.add(disciplina);
    }

    // Atualiza os dados de uma disciplina já cadastrada e verifica duplicidade de código.

    public void editar(Disciplina disciplina, String nome, String professor, String codigo) {
        if (!disciplinas.contains(disciplina)) throw new IllegalArgumentException("Disciplina não encontrada.");
        validar(nome, professor, codigo);
        for (Disciplina atual : disciplinas) {
            if (atual != disciplina && atual.getCodigo().equalsIgnoreCase(codigo)) {
                throw new IllegalArgumentException("Já existe uma disciplina com esse código.");
            }
        }
        disciplina.setNome(nome);
        disciplina.setProfessor(professor);
        disciplina.setCodigo(codigo);
    }

    // Procura uma disciplina pelo código informado.

    public Disciplina buscar(String codigo) {
        if (codigo == null || codigo.isBlank()) throw new IllegalArgumentException("Informe o código da disciplina.");
        for (Disciplina disciplina : disciplinas) {
            if (disciplina.getCodigo().equalsIgnoreCase(codigo)) return disciplina;
        }
        throw new IllegalArgumentException("Disciplina não encontrada.");
    }

    // Remove uma disciplina somente quando ela não possui atividades vinculadas.

    public void remover(Disciplina disciplina) {
        if (!disciplinas.contains(disciplina)) throw new IllegalArgumentException("Disciplina não encontrada.");
        if (!disciplina.getAtividades().isEmpty()) {
            throw new IllegalArgumentException("Remova as atividades vinculadas antes de excluir a disciplina.");
        }
        disciplinas.remove(disciplina);
    }

    // Retorna uma cópia da lista de disciplinas.

    public List<Disciplina> listar() {
        return List.copyOf(disciplinas);
    }

    // Confere os campos obrigatórios da disciplina.

    private void validar(String nome, String professor, String codigo) {
        if (nome == null || nome.isBlank() || codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Preencha o nome e o código da disciplina.");
        }
    }
}

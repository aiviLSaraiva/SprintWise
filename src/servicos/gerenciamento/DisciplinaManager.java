package gerenciamento;

import excecoes.DisciplinaComAtividadesException;
import excecoes.DisciplinaDuplicadaException;
import excecoes.DisciplinaNaoEncontradaException;

import modelo.Disciplina;

import java.util.List;
import java.util.ArrayList;

public class DisciplinaManager {

    private List<Disciplina> disciplinas;

    public DisciplinaManager() {
        this.disciplinas = new ArrayList<>();
    }

    public void cadastrarDisciplina(Disciplina nova)
            throws DisciplinaDuplicadaException {

        if (nova == null) {
            throw new IllegalArgumentException(
                "A disciplina não pode ser nula.");
        }

        for (Disciplina disciplina : disciplinas) {
            if (disciplina.getCodigo().equalsIgnoreCase(nova.getCodigo())) {
                throw new DisciplinaDuplicadaException(
                    "Já existe uma disciplina cadastrada com esse código.");
            }
        }

        this.disciplinas.add(nova);
    }

    public Disciplina buscarDisciplina(String codigo)
            throws DisciplinaNaoEncontradaException {

        for (Disciplina disciplina : disciplinas) {
            if (disciplina.getCodigo().equalsIgnoreCase(codigo)) {
                return disciplina;
            }
        }

        throw new DisciplinaNaoEncontradaException(
            "Disciplina não cadastrada.");
    }

    public void removerDisciplina(String codigo)
            throws DisciplinaNaoEncontradaException,
                   DisciplinaComAtividadesException {

        Disciplina disciplina = buscarDisciplina(codigo);

        if (!disciplina.getAtividades().isEmpty()) {
            throw new DisciplinaComAtividadesException(
                "Não é possível remover disciplinas com atividades cadastradas.");
        }

        disciplinas.remove(disciplina);
    }

    public List<Disciplina> listarDisciplinas() {
        return List.copyOf(disciplinas);
    }

    public void editarDisciplina(String codigoAtual, String novoNome,
                                 String novoProfessor, String novoCodigo)
            throws DisciplinaNaoEncontradaException,
                   DisciplinaDuplicadaException {

        Disciplina disciplina = buscarDisciplina(codigoAtual);

        for (Disciplina outra : disciplinas) {
            if (outra != disciplina &&
                outra.getCodigo().equalsIgnoreCase(novoCodigo)) {

                throw new DisciplinaDuplicadaException(
                    "Já existe uma disciplina cadastrada com esse código.");
            }
        }

        disciplina.setNome(novoNome);
        disciplina.setCodigo(novoCodigo);
        disciplina.setProfessor(novoProfessor);
    }
}

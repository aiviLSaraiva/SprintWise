package gerenciamento;

import excecoes.*;

import modelo.Extracurricular;

import java.util.List;
import java.util.ArrayList;

public class ExtracurricularManager {

    private List<Extracurricular> extracurriculares;

    public ExtracurricularManager() {
        this.extracurriculares = new ArrayList<>();
    }

    public void cadastrarExtracurricular(Extracurricular novo)
            throws AtividadeDuplicadaException {

        if (novo == null) {
            throw new IllegalArgumentException(
                    "O extracurricular não pode ser nulo.");
        }

        validarDados(novo.getNome());

        for (Extracurricular extracurricular : extracurriculares) {
            if (extracurricular.getNome().equalsIgnoreCase(
                    novo.getNome())) {

                throw new AtividadeDuplicadaException(
                        "Já existe um extracurricular cadastrado com esse nome.");
            }
        }

        this.extracurriculares.add(novo);
    }

    public Extracurricular buscarExtracurricular(String nome)
            throws AtividadeNaoEncontradaException {

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome não pode ser vazio.");
        }

        for (Extracurricular extracurricular : extracurriculares) {
            if (extracurricular.getNome().equalsIgnoreCase(nome)) {
                return extracurricular;
            }
        }

        throw new AtividadeNaoEncontradaException(
                "Extracurricular não encontrado.");
    }

    public void removerExtracurricular(String nome)
            throws AtividadeNaoEncontradaException,
            DisciplinaComAtividadesException {

        Extracurricular extracurricular = buscarExtracurricular(nome);

        if (!extracurricular.getAtividades().isEmpty()) {
            throw new DisciplinaComAtividadesException(
                    "Não é possível remover um extracurricular com atividades cadastradas.");
        }

        extracurriculares.remove(extracurricular);
    }

    public List<Extracurricular> listarExtracurriculares() {
        return List.copyOf(extracurriculares);
    }

    public void editarExtracurricular(String nomeAtual,
                                      String novoNome,
                                      String novaDescricao)
            throws AtividadeNaoEncontradaException,
            AtividadeDuplicadaException {

        Extracurricular extracurricular =
                buscarExtracurricular(nomeAtual);

        validarDados(novoNome);

        for (Extracurricular outro : extracurriculares) {
            if (outro != extracurricular &&
                    outro.getNome().equalsIgnoreCase(novoNome)) {

                throw new AtividadeDuplicadaException(
                        "Já existe um extracurricular cadastrado com esse nome.");
            }
        }

        extracurricular.setNome(novoNome);
        extracurricular.setDescricao(novaDescricao);
    }

    private void validarDados(String nome) {

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome do extracurricular não pode ser vazio.");
        }
    }
}

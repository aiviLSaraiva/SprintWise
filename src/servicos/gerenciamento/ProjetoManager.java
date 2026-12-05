package gerenciamento;

import excecoes.*;

import modelo.Projeto;

import java.util.List;
import java.util.ArrayList;

public class ProjetoManager {

    private List<Projeto> projetos;

    public ProjetoManager() {
        this.projetos = new ArrayList<>();
    }

    public void cadastrarProjeto(Projeto novo)
            throws ProjetoDuplicadoException {

        if (novo == null) {
            throw new IllegalArgumentException(
                    "O projeto não pode ser nulo.");
        }

        for (Projeto projeto : projetos) {
            if (projeto.getTitulo().equalsIgnoreCase(novo.getTitulo())) {
                throw new ProjetoDuplicadoException(
                        "Já existe um projeto com esse título.");
            }
        }

        this.projetos.add(novo);
    }

    public Projeto buscarProjeto(String titulo)
            throws ProjetoNaoEncontradoException {

        for (Projeto projeto : projetos) {
            if (projeto.getTitulo().equalsIgnoreCase(titulo)) {
                return projeto;
            }
        }

        throw new ProjetoNaoEncontradoException(
                "Projeto não encontrado.");
    }

    public void removerProjeto(Projeto projeto)
            throws ProjetoNaoEncontradoException,
            ProjetoComTarefasException {

        if (projeto == null || !projetos.contains(projeto)) {
            throw new ProjetoNaoEncontradoException(
                    "Projeto não cadastrado.");
        }

        if (!projeto.listarTarefas().isEmpty()) {
            throw new ProjetoComTarefasException(
                    "Não é possível remover um projeto que possui tarefas.");
        }

        projetos.remove(projeto);
    }

    public List<Projeto> listarProjetos() {
        return List.copyOf(projetos);
    }
}


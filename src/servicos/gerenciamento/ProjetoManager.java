package gerenciamento;

import excecoes.*;

import modelo.Projeto;
import modelo.Tarefa;

import java.time.LocalDate;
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

    public void editarProjeto(String tituloAtual, String novoTitulo,
                              String novaDescricao, LocalDate novoPrazoFinal)
            throws ProjetoNaoEncontradoException,
                   ProjetoDuplicadoException,
                   PrazoTarefaInvalidoException {

        Projeto projeto = buscarProjeto(tituloAtual);

        if (novoTitulo == null || novoTitulo.isBlank()) {
            throw new IllegalArgumentException(
                "O título não pode ser vazio.");
        }

        for (Projeto outro : projetos) {
            if (outro != projeto &&
                outro.getTitulo().equalsIgnoreCase(novoTitulo)) {

                throw new ProjetoDuplicadoException(
                    "Já existe um projeto com esse título.");
            }
        }

        projeto.setTitulo(novoTitulo);
        projeto.setDescricao(novaDescricao);
        projeto.setPrazoFinal(novoPrazoFinal);
    }
}


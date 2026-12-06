package gerenciamento;

import excecoes.*;

import modelo.Projeto;
import modelo.Componente;
import modelo.Tarefa;
import modelo.Atividade;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class ProjetoManager {

    private List<Projeto> projetos;

    public ProjetoManager() {
        this.projetos = new ArrayList<>();
    }

    public void cadastrarProjeto(Projeto novo)
            throws ProjetoDuplicadoException,
                   AtividadeDuplicadaException {

        if (novo == null) {
            throw new IllegalArgumentException(
                "O projeto não pode ser nulo.");
        }

        if (novo.getTitulo() == null || novo.getTitulo().isBlank()) {
            throw new IllegalArgumentException(
                "O título do projeto não pode ser vazio.");
        }

        for (Projeto projeto : projetos) {
            if (projeto.getTitulo().equalsIgnoreCase(
                    novo.getTitulo())) {

                throw new ProjetoDuplicadoException(
                    "Já existe um projeto com esse título.");
            }
        }

        if (novo.getComponente() != null) {
            novo.getComponente().adicionarAtividade(novo);
        }

        this.projetos.add(novo);
    }

    public Projeto buscarProjeto(String titulo)
            throws ProjetoNaoEncontradoException {

        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException(
                "O título não pode ser vazio.");
        }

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
                   ProjetoComTarefasException,
                   AtividadeNaoEncontradaException {

        if (projeto == null || !projetos.contains(projeto)) {
            throw new ProjetoNaoEncontradoException(
                "Projeto não cadastrado.");
        }

        if (!projeto.listarTarefas().isEmpty()) {
            throw new ProjetoComTarefasException(
                "Não é possível remover um projeto que possui tarefas.");
        }

        if (projeto.getComponente() != null) {
            projeto.getComponente().removerAtividade(projeto);
        }

        projetos.remove(projeto);
    }

    public List<Projeto> listarProjetos() {
        return List.copyOf(projetos);
    }

    public void editarProjeto(String tituloAtual,
                              String novoTitulo,
                              String novaDescricao,
                              LocalDate novoPrazoFinal)
            throws ProjetoNaoEncontradoException,
                   ProjetoDuplicadoException,
                   PrazoTarefaInvalidoException,
                   AtividadeDuplicadaException,
                   AtividadeNaoEncontradaException {

        Projeto projeto = buscarProjeto(tituloAtual);

        if (novoTitulo == null || novoTitulo.isBlank()) {
            throw new IllegalArgumentException(
                "O título não pode ser vazio.");
        }

        if (novoPrazoFinal == null ||
                novoPrazoFinal.isBefore(projeto.getDataCriacao())) {

            throw new IllegalArgumentException(
                "O prazo final não pode ser nulo ou anterior à data de criação.");
        }

        for (Projeto outro : projetos) {
            if (outro != projeto &&
                    outro.getTitulo().equalsIgnoreCase(novoTitulo)) {

                throw new ProjetoDuplicadoException(
                    "Já existe um projeto com esse título.");
            }
        }

        for (Tarefa tarefa : projeto.listarTarefas()) {
            if (tarefa.getPrazoEntrega().isAfter(novoPrazoFinal)) {
                throw new PrazoTarefaInvalidoException(
                    "O novo prazo final é anterior ao prazo de uma tarefa.");
            }
        }

        Componente componente = projeto.getComponente();

        if (componente != null) {
            for (Atividade atividade : componente.getAtividades()) {
                if (atividade != projeto &&
                        atividade.getTitulo().equalsIgnoreCase(novoTitulo)) {

                    throw new AtividadeDuplicadaException(
                        "Já existe uma atividade com esse título neste componente.");
                }
            }

            componente.alterarTituloAtividade(projeto, novoTitulo);

        } else {
            projeto.setTitulo(novoTitulo);
        }

        projeto.setDescricao(novaDescricao);
        projeto.setPrazoFinal(novoPrazoFinal);
    }
}


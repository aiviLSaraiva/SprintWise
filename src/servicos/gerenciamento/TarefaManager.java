package gerenciamento;

import excecoes.*;
import modelo.*;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class TarefaManager {

    private List<Tarefa> tarefas;

    public TarefaManager() {
        this.tarefas = new ArrayList<>();
    }

    public void cadastrarTarefa(Tarefa nova)
            throws TarefaDuplicadaException,
                   PrazoTarefaInvalidoException,
                   AtividadeDuplicadaException {

        if (nova == null) {
            throw new IllegalArgumentException(
                "A tarefa não pode ser nula.");
        }

        if (nova.getTitulo() == null || nova.getTitulo().isBlank()) {
            throw new IllegalArgumentException(
                "O título não pode ser vazio.");
        }

        for (Tarefa tarefa : tarefas) {
            if (tarefa.getTitulo().equalsIgnoreCase(nova.getTitulo())
                    && tarefa.getProjeto() == nova.getProjeto()
                    && tarefa.getComponente() == nova.getComponente()) {

                throw new TarefaDuplicadaException(
                    "Já existe uma tarefa com esse título neste contexto.");
            }
        }

        if (nova.getProjeto() != null) {
            nova.getProjeto().adicionarTarefa(nova);
        } else {
            nova.getComponente().adicionarAtividade(nova);
        }

        this.tarefas.add(nova);
    }

    public Tarefa buscarTarefa(String titulo, Projeto projeto,
                               Componente componente)
            throws TarefaNaoEncontradaException {

        for (Tarefa tarefa : tarefas) {

            if (titulo != null
                    && tarefa.getTitulo().equalsIgnoreCase(titulo)
                    && tarefa.getProjeto() == projeto
                    && tarefa.getComponente() == componente) {

                return tarefa;
            }
        }

        throw new TarefaNaoEncontradaException(
            "A tarefa não foi encontrada.");
    }

    public void removerTarefa(String titulo, Projeto projeto,
                              Componente componente)
            throws TarefaNaoEncontradaException,
                   AtividadeNaoEncontradaException {

        Tarefa tarefa = buscarTarefa(titulo, projeto, componente);

        if (projeto != null) {
            projeto.removerTarefa(tarefa);
        } else {
            componente.removerAtividade(tarefa);
        }

        tarefas.remove(tarefa);
    }

    public void editarTarefa(String tituloAtual, Projeto projeto,
                             Componente componente, String novoTitulo,
                             String novaDescricao, LocalDate novoPrazo,
                             String novaPrioridade, String novoStatus)
            throws TarefaNaoEncontradaException,
                   TarefaDuplicadaException,
                   PrazoTarefaInvalidoException,
                   AtividadeDuplicadaException,
                   AtividadeNaoEncontradaException {

        Tarefa tarefa = buscarTarefa(
            tituloAtual, projeto, componente);

        if (novoTitulo == null || novoTitulo.isBlank()) {
            throw new IllegalArgumentException(
                "O título não pode ser vazio.");
        }

        for (Tarefa outra : tarefas) {
            if (outra != tarefa
                    && outra.getTitulo().equalsIgnoreCase(novoTitulo)
                    && outra.getProjeto() == projeto
                    && outra.getComponente() == componente) {

                throw new TarefaDuplicadaException(
                    "Já existe uma tarefa com esse título neste contexto.");
            }
        }

        if (novoPrazo == null) {
            throw new IllegalArgumentException(
                "O prazo não pode ser nulo.");
        }

        if (projeto != null
                && novoPrazo.isAfter(projeto.getPrazoFinal())) {

            throw new PrazoTarefaInvalidoException(
                "O prazo da tarefa ultrapassa o prazo final do projeto.");
        }

        Tarefa.validarPrioridade(novaPrioridade);
        Tarefa.validarStatus(novoStatus);

        if (projeto == null) {
            componente.alterarTituloAtividade(tarefa, novoTitulo);
        } else {
            tarefa.setTitulo(novoTitulo);
        }

        tarefa.setDescricao(novaDescricao);
        tarefa.setPrazoEntrega(novoPrazo);
        tarefa.setPrioridade(novaPrioridade);
        tarefa.setStatus(novoStatus);
    }

    public List<Tarefa> listarTarefas() {
        return List.copyOf(this.tarefas);
    }
}

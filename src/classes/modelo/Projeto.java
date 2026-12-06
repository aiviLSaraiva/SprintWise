package modelo;

import excecoes.*;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class Projeto extends Atividade {

    private LocalDate prazoFinal;
    private final LocalDate dataCriacao;
    private List<Tarefa> tarefas;

    public Projeto(String titulo, String descricao,
                   LocalDate prazoFinal, LocalDate dataCriacao,
                   Componente componente) {

        super(titulo, descricao, componente);

        if (prazoFinal == null || dataCriacao == null) {
            throw new IllegalArgumentException(
                "As datas não podem ser nulas.");
        }

        if (prazoFinal.isBefore(dataCriacao)) {
            throw new IllegalArgumentException(
                "O prazo final não pode ser anterior à data de criação.");
        }

        this.prazoFinal = prazoFinal;
        this.dataCriacao = dataCriacao;
        this.tarefas = new ArrayList<>();
    }

    public LocalDate getPrazoFinal() {
        return this.prazoFinal;
    }

    public LocalDate getDataCriacao() {
        return this.dataCriacao;
    }

    public void setPrazoFinal(LocalDate prazoFinal)
            throws PrazoTarefaInvalidoException {

        if (prazoFinal == null ||
                prazoFinal.isBefore(this.dataCriacao)) {

            throw new IllegalArgumentException(
                "O prazo final não pode ser nulo ou anterior à data de criação.");
        }

        for (Tarefa tarefa : tarefas) {
            if (tarefa.getPrazoEntrega().isAfter(prazoFinal)) {
                throw new PrazoTarefaInvalidoException(
                    "O novo prazo final é anterior ao prazo de uma tarefa.");
            }
        }

        this.prazoFinal = prazoFinal;
    }

    public void adicionarTarefa(Tarefa tarefa)
            throws TarefaDuplicadaException,
                   PrazoTarefaInvalidoException {

        if (tarefa == null) {
            throw new IllegalArgumentException(
                "A tarefa não pode ser nula.");
        }

        if (tarefa.getProjeto() != this) {
            throw new IllegalArgumentException(
                "A tarefa não pertence a este projeto.");
        }

        for (Tarefa existente : tarefas) {
            if (existente.getTitulo().equalsIgnoreCase(
                    tarefa.getTitulo())) {

                throw new TarefaDuplicadaException(
                    "Já existe uma tarefa com esse título no projeto.");
            }
        }

        if (tarefa.getPrazoEntrega().isAfter(this.prazoFinal)) {
            throw new PrazoTarefaInvalidoException(
                "O prazo da tarefa ultrapassa o prazo final do projeto.");
        }

        this.tarefas.add(tarefa);
    }

    public void removerTarefa(Tarefa tarefa)
            throws TarefaNaoEncontradaException {

        if (!this.tarefas.remove(tarefa)) {
            throw new TarefaNaoEncontradaException(
                "A tarefa não foi encontrada neste projeto.");
        }
    }

    public List<Tarefa> listarTarefas() {
        return List.copyOf(this.tarefas);
    }
}

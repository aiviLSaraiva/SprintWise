package modelo;

import excecoes.*;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

public class Projeto extends Atividade {

    private LocalDate prazoFinal;
    private LocalDate dataCriacao;
    private List<Tarefa> tarefas;

    public Projeto(String titulo, String descricao,
                   LocalDate prazoFinal, LocalDate dataCriacao,
                   Componente componente) {

        super(titulo, descricao, componente);

        if (prazoFinal == null || dataCriacao == null) {
            throw new IllegalArgumentException("As datas não podem ser nulas.");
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

    public void adicionarTarefa(Tarefa tarefa)
            throws TarefaDuplicadaException, PrazoTarefaInvalidoException {

        if (tarefa == null) {
            throw new IllegalArgumentException("A tarefa não pode ser nula.");
        }

        if (this.tarefas.contains(tarefa)) {
            throw new TarefaDuplicadaException(
                "Esta tarefa já está cadastrada no projeto.");
        }

        if (tarefa.getPrazoEntrega().isAfter(this.prazoFinal)) {
            throw new PrazoTarefaInvalidoException(
                "O prazo da tarefa ultrapassa o prazo final do projeto.");
        }

        if (!Objects.equals(this.getComponente(), tarefa.getComponente())) {
            throw new IllegalArgumentException(
                "A tarefa deve pertencer ao mesmo componente do projeto.");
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


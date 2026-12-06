package modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Projeto extends Atividade {
    private static final long serialVersionUID = 1L;
    private LocalDate prazoFinal;
    private LocalDate dataCriacao;
    private Disciplina disciplina;
    private List<Tarefa> tarefas;

    public Projeto(String titulo, String descricao, LocalDate prazo, LocalDate criacao, Disciplina disciplina) {
        super(titulo, descricao);
        validarDatas(prazo, criacao);
        this.prazoFinal = prazo;
        this.disciplina = disciplina;
        this.dataCriacao = criacao;
        this.tarefas = new ArrayList<>();
    }

    public Disciplina getDisciplina() { return disciplina; }
    public LocalDate getPrazoFinal() { return prazoFinal; }
    public LocalDate getDataCriacao() { return dataCriacao; }

    public void setPrazoFinal(LocalDate prazoFinal) {
        validarDatas(prazoFinal, dataCriacao);
        for (Tarefa tarefa : tarefas) {
            if (tarefa.getPrazoEntrega().isAfter(prazoFinal)) {
                throw new IllegalArgumentException("O prazo final não pode ser anterior ao prazo de uma tarefa.");
            }
        }
        this.prazoFinal = prazoFinal;
    }

    public void setDataCriacao(LocalDate dataCriacao) {
        validarDatas(prazoFinal, dataCriacao);
        this.dataCriacao = dataCriacao;
    }

    public void adicionarTarefa(Tarefa tarefa) {
        if (tarefa == null) return;
        if (tarefa.getProjeto() != this) {
            throw new IllegalArgumentException("A tarefa deve estar vinculada a este projeto.");
        }
        if (tarefa.getPrazoEntrega().isAfter(prazoFinal)) {
            throw new IllegalArgumentException("O prazo da tarefa ultrapassa o prazo final do projeto.");
        }
        for (Tarefa existente : tarefas) {
            if (existente.getTitulo().equalsIgnoreCase(tarefa.getTitulo())) {
                throw new IllegalArgumentException("Já existe uma tarefa com esse título no projeto.");
            }
        }
        if (!tarefas.contains(tarefa)) tarefas.add(tarefa);
    }

    public void removerTarefa(Tarefa tarefa) { tarefas.remove(tarefa); }
    public List<Tarefa> listarTarefas() { return Collections.unmodifiableList(tarefas); }

    private void validarDatas(LocalDate prazo, LocalDate criacao) {
        if (prazo == null || criacao == null || prazo.isBefore(criacao)) {
            throw new IllegalArgumentException("As datas do projeto são inválidas.");
        }
    }

    @Override
    public String toString() { return getTitulo(); }
}

package modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Representa um projeto acadêmico, com prazo final, data de criação e uma lista de tarefas.
public class Projeto extends Atividade {
    private static final long serialVersionUID = 1L;
    private LocalDate prazoFinal;
    private LocalDate dataCriacao;
    private List<Tarefa> tarefas;

    public Projeto(String titulo, String descricao, LocalDate prazo, LocalDate criacao, Componente componente) {
        super(titulo, descricao, componente);
        validarDatas(prazo, criacao);
        this.prazoFinal = prazo;
        this.dataCriacao = criacao;
        this.tarefas = new ArrayList<>();
    }

    // Retorna a disciplina associada, quando houver.

    public Disciplina getDisciplina() {
        return getComponente() instanceof Disciplina ? (Disciplina) getComponente() : null;
    }
    // Retorna a data limite do projeto.
    public LocalDate getPrazoFinal() { return prazoFinal; }
    // Retorna a data em que o projeto foi criado.
    public LocalDate getDataCriacao() { return dataCriacao; }

    // Altera o prazo final, sem permitir que fique antes do prazo de uma tarefa.

    public void setPrazoFinal(LocalDate prazoFinal) {
        validarDatas(prazoFinal, dataCriacao);
        for (Tarefa tarefa : tarefas) {
            if (tarefa.getPrazoEntrega().isAfter(prazoFinal)) {
                throw new IllegalArgumentException("O prazo final não pode ser anterior ao prazo de uma tarefa.");
            }
        }
        this.prazoFinal = prazoFinal;
    }

    // Atualiza a data de criação depois de validar as datas.

    public void setDataCriacao(LocalDate dataCriacao) {
        validarDatas(prazoFinal, dataCriacao);
        this.dataCriacao = dataCriacao;
    }

    // Vincula uma tarefa ao projeto após conferir associação, prazo e título duplicado.

    public void adicionarTarefa(Tarefa tarefa) {
        if (tarefa == null) throw new IllegalArgumentException("A tarefa não pode ser nula.");
        if (tarefa.getProjeto() != this) throw new IllegalArgumentException("A tarefa deve estar vinculada a este projeto.");
        if (tarefa.getPrazoEntrega().isAfter(prazoFinal)) throw new IllegalArgumentException("O prazo da tarefa ultrapassa o prazo final do projeto.");
        for (Tarefa existente : tarefas) {
            if (existente.getTitulo().equalsIgnoreCase(tarefa.getTitulo())) {
                throw new IllegalArgumentException("Já existe uma tarefa com esse título no projeto.");
            }
        }
        if (!tarefas.contains(tarefa)) tarefas.add(tarefa);
    }

    // Remove uma tarefa da lista do projeto.

    public void removerTarefa(Tarefa tarefa) {
        if (!tarefas.remove(tarefa)) throw new IllegalArgumentException("Tarefa não encontrada no projeto.");
    }

    // Retorna uma lista que não permite alterações diretas nas tarefas do projeto.

    public List<Tarefa> listarTarefas() { return Collections.unmodifiableList(tarefas); }

    // Garante que as datas existam e que o prazo não seja anterior à criação.

    private void validarDatas(LocalDate prazo, LocalDate criacao) {
        if (prazo == null || criacao == null || prazo.isBefore(criacao)) {
            throw new IllegalArgumentException("As datas do projeto são inválidas.");
        }
    }

    @Override
    // Retorna o título para exibição.
    public String toString() { return getTitulo(); }
}

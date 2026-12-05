
package modelo;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class Projeto extends Atividade {

    private LocalDate prazoFinal;
    private LocalDate dataCriacao;
    private List<Tarefa> tarefas;

    public Projeto(String titulo, String descricao,
                   LocalDate prazoFinal, LocalDate dataCriacao,
                   Componente componente) {

        super(titulo, descricao, componente);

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

    public void adicionarTarefa(Tarefa tarefa) {
        this.tarefas.add(tarefa);
    }

    public void removerTarefa(Tarefa tarefa) {
        this.tarefas.remove(tarefa);
    }

    public List<Tarefa> listarTarefas() {
        return List.copyOf(this.tarefas);
    }
}

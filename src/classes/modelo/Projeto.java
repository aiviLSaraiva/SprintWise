
package modelo;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class Projeto extends Atividade {

    private LocalDate prazoFinal;
    private LocalDate dataCriacao;
    private Componentes componente;
    private List<Tarefa> tarefas;

    public Projeto(String titulo, String descricao,
                   LocalDate prazoFinal, LocalDate dataCriacao,
                   Componentes componente) {

        super(titulo, descricao);

        this.prazoFinal = prazoFinal;
        this.dataCriacao = dataCriacao;
        this.componente = componente;
        this.tarefas = new ArrayList<>();
    }

    public Componentes getComponente() {
        return this.componente;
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

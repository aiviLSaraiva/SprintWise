package modelo;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

public class Projeto extends Atividade {
    private LocalDate prazoFinal;
    private LocalDate dataCriacao;
    private Disciplina disciplina;
    private List<Tarefa> tarefas;

    public Projeto(String titulo, String descricao, LocalDate prazo, LocalDate criacao, Disciplina disciplina) {
        super(titulo, descricao);
        this.prazoFinal = prazo;
        this.disciplina = disciplina;
        this.dataCriacao = criacao;
        this.tarefas = new ArrayList<>();
    }
    public Disciplina getDisciplina() {return disciplina;}
    public LocalDate getPrazoFinal() {return prazoFinal;}
    public LocalDate getDataCriacao() {return dataCriacao;}

    public void setPrazoFinal(LocalDate prazoFinal) { this.prazoFinal = prazoFinal; }
    public void setDataCriacao(LocalDate dataCriacao) { this.dataCriacao = dataCriacao; }
    public void setDisciplina(Disciplina disciplina) { this.disciplina = disciplina; }

    public void adicionarTarefa(Tarefa tarefa){
        if (tarefa != null && !tarefas.contains(tarefa)) {
            tarefas.add(tarefa);
        }
    }
    public void removerTarefa(Tarefa tarefa){
        tarefas.remove(tarefa);
    }
    public List<Tarefa> listarTarefas(){
        return Collections.unmodifiableList(tarefas);
    }
}

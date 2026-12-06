package modelo;

import java.time.LocalDate;

public class Tarefa extends Atividade {

    private LocalDate prazoEntrega;
    private String prioridade;
    private String status;
    private Projeto projeto;

    public Tarefa(String titulo, String descricao,
                  LocalDate prazoEntrega, String prioridade,
                  String status, Projeto projeto, Componente componente) {

        super(titulo, descricao,
              projeto != null ? projeto.getComponente() : componente);

        if (projeto == null && componente == null) {
            throw new IllegalArgumentException(
                "A tarefa deve pertencer a um componente ou projeto.");
        }

        this.prazoEntrega = prazoEntrega;
        this.prioridade = prioridade;
        this.status = status;
        this.projeto = projeto;
    }

    public LocalDate getPrazoEntrega() {
        return this.prazoEntrega;
    }

    public String getPrioridade() {
        return this.prioridade;
    }

    public String getStatus() {
        return this.status;
    }

    public Projeto getProjeto() {
        return this.projeto;
    }

    public void setPrazoEntrega(LocalDate prazoEntrega) {
        this.prazoEntrega = prazoEntrega;
    }

    public void setPrioridade(String prioridade) {
        this.prioridade = prioridade;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

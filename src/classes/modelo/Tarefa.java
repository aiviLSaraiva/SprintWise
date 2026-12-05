package modelo;

import java.time.LocalDate;

public class Tarefa extends Atividade {

    private LocalDate prazoEntrega;
    private String prioridade;
    private String status;
    private Componentes componente;
    private Projeto projeto;

    public Tarefa(String titulo, String descricao, LocalDate prazo,
                  String prioridade, String status,
                  Componentes componente, Projeto projeto) {

        super(titulo, descricao);

        this.prazoEntrega = prazo;
        this.prioridade = prioridade;
        this.status = status;
        this.componente = componente;
        this.projeto = projeto;
    }

    public LocalDate getPrazoEntrega() {
        return prazoEntrega;
    }

    public String getPrioridade() {
        return prioridade;
    }

    public String getStatus() {
        return status;
    }

    public Componentes getComponente() {
        return componente;
    }

    public Projeto getProjeto() {
        return projeto;
    }
}

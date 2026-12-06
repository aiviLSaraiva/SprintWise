package modelo;

import java.time.LocalDate;

public class Tarefa extends Atividade {
    private static final long serialVersionUID = 1L;
    private LocalDate prazoEntrega;
    private String prioridade;
    private String status;
    private Disciplina disciplina;
    private Projeto projeto;

    public Tarefa(String titulo, String descricao, LocalDate prazo, String prioridade,
                  String status, Disciplina disciplina, Projeto projeto) {
        super(titulo, descricao);
        validarPrazo(prazo, projeto);
        validarPrioridade(prioridade);
        validarStatus(status);
        this.prazoEntrega = prazo;
        this.prioridade = prioridade;
        this.status = status;
        this.disciplina = disciplina;
        this.projeto = projeto;
    }

    public LocalDate getPrazoEntrega() { return prazoEntrega; }
    public String getPrioridade() { return prioridade; }
    public String getStatus() { return status; }
    public Disciplina getDisciplina() { return disciplina; }
    public Projeto getProjeto() { return projeto; }

    public void setPrazoEntrega(LocalDate prazoEntrega) {
        validarPrazo(prazoEntrega, projeto);
        this.prazoEntrega = prazoEntrega;
    }

    public void setPrioridade(String prioridade) {
        validarPrioridade(prioridade);
        this.prioridade = prioridade;
    }

    public void setStatus(String status) {
        validarStatus(status);
        this.status = status;
    }

    public static void validarPrioridade(String prioridade) {
        if (prioridade == null || !(prioridade.equalsIgnoreCase("Baixa")
                || prioridade.equalsIgnoreCase("Média")
                || prioridade.equalsIgnoreCase("Alta"))) {
            throw new IllegalArgumentException("Prioridade inválida. Use Baixa, Média ou Alta.");
        }
    }

    public static void validarStatus(String status) {
        if (status == null || !(status.equalsIgnoreCase("Pendente")
                || status.equalsIgnoreCase("Em andamento")
                || status.equalsIgnoreCase("Concluída"))) {
            throw new IllegalArgumentException("Status inválido. Use Pendente, Em andamento ou Concluída.");
        }
    }

    private static void validarPrazo(LocalDate prazo, Projeto projeto) {
        if (prazo == null) throw new IllegalArgumentException("O prazo da tarefa não pode ser nulo.");
        if (projeto != null && prazo.isAfter(projeto.getPrazoFinal())) {
            throw new IllegalArgumentException("O prazo da tarefa ultrapassa o prazo final do projeto.");
        }
    }

    @Override
    public String toString() {
        return getTitulo();
    }
}

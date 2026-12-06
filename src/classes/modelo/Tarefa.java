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

        super(titulo, descricao, determinarComponente(projeto, componente));

        if (prazoEntrega == null) {
            throw new IllegalArgumentException(
                "O prazo de entrega não pode ser nulo.");
        }

        if (projeto != null && prazoEntrega.isAfter(projeto.getPrazoFinal())) {
            throw new IllegalArgumentException(
                "O prazo da tarefa ultrapassa o prazo final do projeto.");
        }

        validarPrioridade(prioridade);
        validarStatus(status);

        this.prazoEntrega = prazoEntrega;
        this.prioridade = prioridade;
        this.status = status;
        this.projeto = projeto;
    }

    private static Componente determinarComponente(
            Projeto projeto, Componente componente) {

        if (projeto == null && componente == null) {
            throw new IllegalArgumentException(
                "A tarefa deve pertencer a um componente ou projeto.");
        }

        return projeto != null ? projeto.getComponente() : componente;
    }

    public static void validarPrioridade(String prioridade) {
        if (prioridade == null ||
                !(prioridade.equalsIgnoreCase("Baixa")
                || prioridade.equalsIgnoreCase("Média")
                || prioridade.equalsIgnoreCase("Alta"))) {

            throw new IllegalArgumentException(
                "Prioridade inválida. Use Baixa, Média ou Alta.");
        }
    }

    public static void validarStatus(String status) {
        if (status == null ||
                !(status.equalsIgnoreCase("Pendente")
                || status.equalsIgnoreCase("Em andamento")
                || status.equalsIgnoreCase("Concluída"))) {

            throw new IllegalArgumentException(
                "Status inválido. Use Pendente, Em andamento ou Concluída.");
        }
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
        if (prazoEntrega == null) {
            throw new IllegalArgumentException(
                "O prazo de entrega não pode ser nulo.");
        }

        if (projeto != null &&
                prazoEntrega.isAfter(projeto.getPrazoFinal())) {

            throw new IllegalArgumentException(
                "O prazo da tarefa ultrapassa o prazo final do projeto.");
        }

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
}


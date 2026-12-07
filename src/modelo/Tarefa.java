package modelo;

import java.time.LocalDate;

// Representa uma tarefa, que pode pertencer a um projeto ou ficar vinculada diretamente a um componente.
public class Tarefa extends Atividade {
    private static final long serialVersionUID = 1L;
    private LocalDate prazoEntrega;
    private String prioridade;
    private String status;
    private Projeto projeto;

    public Tarefa(String titulo, String descricao, LocalDate prazo, String prioridade,
                  String status, Componente componente, Projeto projeto) {
        super(titulo, descricao, determinarComponente(componente, projeto));
        validarPrazo(prazo, projeto);
        validarPrioridade(prioridade);
        validarStatus(status);
        this.prazoEntrega = prazo;
        this.prioridade = prioridade;
        this.status = status;
        this.projeto = projeto;
    }

    // Define qual componente será usado, considerando o projeto associado quando existir.

    private static Componente determinarComponente(Componente componente, Projeto projeto) {
        if (projeto == null && componente == null) {
            throw new IllegalArgumentException("A tarefa deve pertencer a um projeto ou componente.");
        }
        if (projeto != null && componente != null && projeto.getComponente() != componente) {
            throw new IllegalArgumentException("A tarefa deve usar o componente do projeto.");
        }
        return projeto != null ? projeto.getComponente() : componente;
    }

    // Retorna a data limite da tarefa.

    public LocalDate getPrazoEntrega() { return prazoEntrega; }
    // Retorna a prioridade da tarefa.
    public String getPrioridade() { return prioridade; }
    // Retorna o status atual da tarefa.
    public String getStatus() { return status; }
    // Retorna o projeto ao qual a tarefa pertence, se houver.
    public Projeto getProjeto() { return projeto; }
    // Retorna a disciplina associada, quando o componente for uma disciplina.
    public Disciplina getDisciplina() {
        return getComponente() instanceof Disciplina ? (Disciplina) getComponente() : null;
    }

    // Atualiza o prazo, respeitando também o prazo final do projeto.

    public void setPrazoEntrega(LocalDate prazoEntrega) {
        validarPrazo(prazoEntrega, projeto);
        this.prazoEntrega = prazoEntrega;
    }
    // Altera a prioridade depois de validar o valor.
    public void setPrioridade(String prioridade) {
        validarPrioridade(prioridade);
        this.prioridade = prioridade;
    }
    // Altera o status depois de validar o valor.
    public void setStatus(String status) {
        validarStatus(status);
        this.status = status;
    }

    // Aceita somente Baixa, Média ou Alta.

    public static void validarPrioridade(String prioridade) {
        if (prioridade == null || !(prioridade.equalsIgnoreCase("Baixa")
                || prioridade.equalsIgnoreCase("Média") || prioridade.equalsIgnoreCase("Alta"))) {
            throw new IllegalArgumentException("Prioridade inválida. Use Baixa, Média ou Alta.");
        }
    }

    // Aceita somente Pendente, Em andamento ou Concluída.

    public static void validarStatus(String status) {
        if (status == null || !(status.equalsIgnoreCase("Pendente")
                || status.equalsIgnoreCase("Em andamento") || status.equalsIgnoreCase("Concluída"))) {
            throw new IllegalArgumentException("Status inválido. Use Pendente, Em andamento ou Concluída.");
        }
    }

    // Verifica se o prazo foi informado e se não ultrapassa o prazo do projeto.

    private static void validarPrazo(LocalDate prazo, Projeto projeto) {
        if (prazo == null) throw new IllegalArgumentException("O prazo da tarefa não pode ser nulo.");
        if (projeto != null && prazo.isAfter(projeto.getPrazoFinal())) {
            throw new IllegalArgumentException("O prazo da tarefa ultrapassa o prazo final do projeto.");
        }
    }

    @Override
    // Retorna o título para exibição.
    public String toString() { return getTitulo(); }
}

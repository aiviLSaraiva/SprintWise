package gerenciamento;

import java.time.LocalDate;
import java.util.List;
import modelo.Disciplina;
import modelo.Projeto;
import modelo.Tarefa;

public class TarefaManager {
    private final List<Projeto> projetos;

    public TarefaManager(List<Projeto> projetos) {
        if (projetos == null) throw new IllegalArgumentException("A lista de projetos não pode ser nula.");
        this.projetos = projetos;
    }

    public void cadastrar(Projeto projeto, Tarefa tarefa) {
        validarProjeto(projeto);
        if (tarefa == null || tarefa.getPrazoEntrega() == null) {
            throw new IllegalArgumentException("A tarefa e seu prazo são obrigatórios.");
        }
        if (tarefa.getProjeto() != projeto || tarefa.getDisciplina() != projeto.getDisciplina()) {
            throw new IllegalArgumentException("A tarefa deve pertencer à disciplina e ao projeto selecionados.");
        }
        validarDados(tarefa.getTitulo(), tarefa.getPrioridade(), tarefa.getStatus(), tarefa.getPrazoEntrega(), projeto);
        verificarTitulo(projeto, tarefa, tarefa.getTitulo());
        projeto.adicionarTarefa(tarefa);
        projeto.getDisciplina().adicionarAtividade(tarefa);
    }

    public void editar(Projeto projeto, Tarefa tarefa, String titulo, String descricao,
                       LocalDate prazo, String prioridade, String status) {
        validarProjeto(projeto);
        if (!projeto.listarTarefas().contains(tarefa)) throw new IllegalArgumentException("Tarefa não encontrada.");
        validarDados(titulo, prioridade, status, prazo, projeto);
        verificarTitulo(projeto, tarefa, titulo);
        tarefa.setTitulo(titulo);
        tarefa.setDescricao(descricao);
        tarefa.setPrazoEntrega(prazo);
        tarefa.setPrioridade(prioridade);
        tarefa.setStatus(status);
    }

    public void remover(Projeto projeto, Tarefa tarefa) {
        validarProjeto(projeto);
        if (!projeto.listarTarefas().contains(tarefa)) throw new IllegalArgumentException("Tarefa não encontrada.");
        projeto.removerTarefa(tarefa);
        projeto.getDisciplina().removerAtividade(tarefa);
    }

    public List<Tarefa> listar(Projeto projeto) {
        validarProjeto(projeto);
        return projeto.listarTarefas();
    }

    private void validarProjeto(Projeto projeto) {
        if (projeto == null || !projetos.contains(projeto) || projeto.getDisciplina() == null) {
            throw new IllegalArgumentException("Selecione um projeto cadastrado.");
        }
    }

    private void validarDados(String titulo, String prioridade, String status, LocalDate prazo, Projeto projeto) {
        if (titulo == null || titulo.isBlank() || prazo == null) {
            throw new IllegalArgumentException("Título e prazo da tarefa são obrigatórios.");
        }
        if (prazo.isAfter(projeto.getPrazoFinal())) {
            throw new IllegalArgumentException("O prazo da tarefa ultrapassa o prazo final do projeto.");
        }
        Tarefa.validarPrioridade(prioridade);
        Tarefa.validarStatus(status);
    }

    private void verificarTitulo(Projeto projeto, Tarefa tarefa, String titulo) {
        for (Tarefa atual : projeto.listarTarefas()) {
            if (atual != tarefa && atual.getTitulo().equalsIgnoreCase(titulo)) {
                throw new IllegalArgumentException("Já existe uma tarefa com esse título no projeto.");
            }
        }
    }
}

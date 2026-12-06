package gerenciamento;

import java.time.LocalDate;
import java.util.List;
import modelo.Disciplina;
import modelo.Projeto;
import modelo.Tarefa;

public class ProjetoManager {
    private final List<Projeto> projetos;

    public ProjetoManager(List<Projeto> projetos) {
        if (projetos == null) throw new IllegalArgumentException("A lista de projetos não pode ser nula.");
        this.projetos = projetos;
    }

    public void cadastrar(Projeto projeto) {
        if (projeto == null || projeto.getDisciplina() == null) {
            throw new IllegalArgumentException("O projeto e sua disciplina são obrigatórios.");
        }
        validarTitulo(projeto.getTitulo());
        validarPrazo(projeto.getPrazoFinal(), projeto.getDataCriacao());
        verificarTitulo(projeto, projeto.getTitulo());
        projetos.add(projeto);
        projeto.getDisciplina().adicionarAtividade(projeto);
    }

    public void editar(Projeto projeto, String titulo, String descricao, LocalDate prazoFinal) {
        if (!projetos.contains(projeto)) throw new IllegalArgumentException("Projeto não encontrado.");
        validarTitulo(titulo);
        validarPrazo(prazoFinal, projeto.getDataCriacao());
        verificarTitulo(projeto, titulo);
        for (Tarefa tarefa : projeto.listarTarefas()) {
            if (tarefa.getPrazoEntrega().isAfter(prazoFinal)) {
                throw new IllegalArgumentException("O prazo final não pode ser anterior ao prazo de uma tarefa.");
            }
        }
        projeto.setTitulo(titulo);
        projeto.setDescricao(descricao);
        projeto.setPrazoFinal(prazoFinal);
    }

    public void remover(Projeto projeto) {
        if (!projetos.remove(projeto)) throw new IllegalArgumentException("Projeto não encontrado.");
        Disciplina disciplina = projeto.getDisciplina();
        for (Tarefa tarefa : projeto.listarTarefas()) {
            disciplina.removerAtividade(tarefa);
        }
        for (Tarefa tarefa : projeto.listarTarefas()) {
            projeto.removerTarefa(tarefa);
        }
        disciplina.removerAtividade(projeto);
    }

    public List<Projeto> listar() {
        return List.copyOf(projetos);
    }

    private void verificarTitulo(Projeto projeto, String titulo) {
        for (Projeto atual : projetos) {
            if (atual != projeto && atual.getTitulo().equalsIgnoreCase(titulo)) {
                throw new IllegalArgumentException("Já existe um projeto com esse título.");
            }
        }
    }

    private void validarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) throw new IllegalArgumentException("O título do projeto não pode ser vazio.");
    }

    private void validarPrazo(LocalDate prazo, LocalDate criacao) {
        if (prazo == null || criacao == null || prazo.isBefore(criacao)) {
            throw new IllegalArgumentException("O prazo final não pode ser anterior à data de criação.");
        }
    }
}

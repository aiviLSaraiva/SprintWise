package gerenciamento;

import java.time.LocalDate;
import java.util.List;

import modelo.Componente;
import modelo.Projeto;
import modelo.Tarefa;

public class ProjetoManager implements Gerenciador<Projeto> {

    private final List<Projeto> projetos;

    public ProjetoManager(List<Projeto> projetos) {
        if (projetos == null) {
            throw new IllegalArgumentException(
                "A lista de projetos não pode ser nula."
            );
        }

        this.projetos = projetos;
    }

    @Override
    public void cadastrar(Projeto projeto) {
        if (projeto == null) {
            throw new IllegalArgumentException(
                "O projeto não pode ser nulo."
            );
        }

        validarTitulo(projeto.getTitulo());
        validarPrazo(
            projeto.getPrazoFinal(),
            projeto.getDataCriacao()
        );

        verificarTitulo(projeto, projeto.getTitulo());

        Componente componente = projeto.getComponente();

        if (componente != null) {
            componente.adicionarAtividade(projeto);
        }

        projetos.add(projeto);
    }

    public Projeto buscar(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException(
                "Informe o título do projeto."
            );
        }

        for (Projeto projeto : projetos) {
            if (projeto.getTitulo().equalsIgnoreCase(titulo)) {
                return projeto;
            }
        }

        throw new IllegalArgumentException(
            "Projeto não encontrado."
        );
    }

    public void editar(
        Projeto projeto,
        String titulo,
        String descricao,
        LocalDate prazoFinal
    ) {
        if (!projetos.contains(projeto)) {
            throw new IllegalArgumentException(
                "Projeto não encontrado."
            );
        }

        validarTitulo(titulo);
        validarPrazo(prazoFinal, projeto.getDataCriacao());
        verificarTitulo(projeto, titulo);

        for (Tarefa tarefa : projeto.listarTarefas()) {
            if (tarefa.getPrazoEntrega().isAfter(prazoFinal)) {
                throw new IllegalArgumentException(
                    "O prazo final não pode ser anterior ao prazo de uma tarefa."
                );
            }
        }

        Componente componente = projeto.getComponente();

        if (componente != null) {
            componente.alterarTituloAtividade(projeto, titulo);
        } else {
            projeto.setTitulo(titulo);
        }

        projeto.setDescricao(descricao);
        projeto.setPrazoFinal(prazoFinal);
    }

    @Override
    public void remover(Projeto projeto) {
        if (!projetos.contains(projeto)) {
            throw new IllegalArgumentException(
                "Projeto não encontrado."
            );
        }

        if (!projeto.listarTarefas().isEmpty()) {
            throw new IllegalArgumentException(
                "Remova ou reassocie as tarefas vinculadas antes de excluir o projeto."
            );
        }

        Componente componente = projeto.getComponente();

        if (componente != null) {
            componente.removerAtividade(projeto);
        }

        projetos.remove(projeto);
    }

    @Override
    public List<Projeto> listar() {
        return List.copyOf(projetos);
    }

    private void verificarTitulo(Projeto projeto, String titulo) {
        for (Projeto atual : projetos) {
            if (atual != projeto
                    && atual.getTitulo().equalsIgnoreCase(titulo)) {
                throw new IllegalArgumentException(
                    "Já existe um projeto com esse título."
                );
            }
        }
    }

    private void validarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException(
                "O título do projeto não pode ser vazio."
            );
        }
    }

    private void validarPrazo(
        LocalDate prazo,
        LocalDate criacao
    ) {
        if (prazo == null || criacao == null
                || prazo.isBefore(criacao)) {
            throw new IllegalArgumentException(
                "O prazo final não pode ser anterior à data de criação."
            );
        }
    }
}

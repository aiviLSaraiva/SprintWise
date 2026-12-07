package gerenciamento;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.Componente;
import modelo.Disciplina;
import modelo.Projeto;
import modelo.Tarefa;

// Centraliza o gerenciamento de tarefas de projetos e de tarefas independentes, além de oferecer buscas e filtros.
public class TarefaManager {
    private final List<Projeto> projetos;
    private final List<Componente> componentes;
    private final List<Tarefa> tarefasIndependentes;

    public TarefaManager(List<Projeto> projetos) {
        this(projetos, new ArrayList<Componente>());
    }

    public TarefaManager(List<Projeto> projetos, List<Componente> componentes) {
        if (projetos == null || componentes == null) throw new IllegalArgumentException("As listas não podem ser nulas.");
        this.projetos = projetos;
        this.componentes = componentes;
        this.tarefasIndependentes = new ArrayList<>();
    }

    // Cadastra uma tarefa vinculada a um projeto, conferindo se o projeto e a tarefa correspondem.

    public void cadastrar(Projeto projeto, Tarefa tarefa) {
        if (projeto == null || !projetos.contains(projeto)) throw new IllegalArgumentException("Selecione um projeto cadastrado.");
        if (tarefa == null || tarefa.getProjeto() != projeto) throw new IllegalArgumentException("A tarefa deve pertencer ao projeto selecionado.");
        validarDados(tarefa.getTitulo(), tarefa.getPrioridade(), tarefa.getStatus(), tarefa.getPrazoEntrega(), projeto);
        verificarTitulo(projeto, tarefa, tarefa.getTitulo());
        if (projeto.getComponente() != null) projeto.getComponente().adicionarAtividade(tarefa);
        projeto.adicionarTarefa(tarefa);
    }

    public void cadastrar(Tarefa tarefa) {
        if (tarefa == null || tarefa.getProjeto() != null || tarefa.getComponente() == null
                || !componentes.contains(tarefa.getComponente())) {
            throw new IllegalArgumentException("A tarefa independente deve estar vinculada a um componente cadastrado.");
        }
        validarDados(tarefa.getTitulo(), tarefa.getPrioridade(), tarefa.getStatus(), tarefa.getPrazoEntrega(), null);
        verificarTituloIndependente(tarefa, tarefa.getTitulo());
        tarefa.getComponente().adicionarAtividade(tarefa);
        tarefasIndependentes.add(tarefa);
    }

    // Atualiza os dados de uma tarefa vinculada a um projeto.

    public void editar(Projeto projeto, Tarefa tarefa, String titulo, String descricao,
                       LocalDate prazo, String prioridade, String status) {
        if (projeto == null || !projetos.contains(projeto) || !projeto.listarTarefas().contains(tarefa)) {
            throw new IllegalArgumentException("Tarefa não encontrada no projeto.");
        }
        validarDados(titulo, prioridade, status, prazo, projeto);
        verificarTitulo(projeto, tarefa, titulo);
        if (tarefa.getComponente() != null) {
            tarefa.getComponente().alterarTituloAtividade(tarefa, titulo);
        } else {
            tarefa.setTitulo(titulo);
        }
        tarefa.setDescricao(descricao);
        tarefa.setPrazoEntrega(prazo);
        tarefa.setPrioridade(prioridade);
        tarefa.setStatus(status);
    }

    public void editar(Tarefa tarefa, String titulo, String descricao, LocalDate prazo,
                       String prioridade, String status) {
        if (!tarefaIndependenteCadastrada(tarefa)) throw new IllegalArgumentException("Tarefa independente não encontrada.");
        validarDados(titulo, prioridade, status, prazo, null);
        verificarTituloIndependente(tarefa, titulo);
        tarefa.getComponente().alterarTituloAtividade(tarefa, titulo);
        tarefa.setDescricao(descricao);
        tarefa.setPrazoEntrega(prazo);
        tarefa.setPrioridade(prioridade);
        tarefa.setStatus(status);
    }

    // Remove a tarefa do projeto e também da lista de atividades do componente.

    public void remover(Projeto projeto, Tarefa tarefa) {
        if (projeto == null || !projetos.contains(projeto) || !projeto.listarTarefas().contains(tarefa)) {
            throw new IllegalArgumentException("Tarefa não encontrada no projeto.");
        }
        projeto.removerTarefa(tarefa);
        if (projeto.getComponente() != null) projeto.getComponente().removerAtividade(tarefa);
    }

    public void remover(Tarefa tarefa) {
        if (!tarefaIndependenteCadastrada(tarefa)) throw new IllegalArgumentException("Tarefa independente não encontrada.");
        tarefa.getComponente().removerAtividade(tarefa);
        tarefasIndependentes.remove(tarefa);
    }

    // Retorna as tarefas de um projeto cadastrado.

    public List<Tarefa> listar(Projeto projeto) {
        if (projeto == null || !projetos.contains(projeto)) throw new IllegalArgumentException("Selecione um projeto cadastrado.");
        return projeto.listarTarefas();
    }

    // Procura uma tarefa pelo título, projeto e componente.

    public Tarefa buscar(String titulo, Projeto projeto, Componente componente) {
        if (titulo == null || titulo.isBlank()) throw new IllegalArgumentException("Informe o título da tarefa.");
        for (Tarefa tarefa : listarTodas()) {
            if (tarefa.getTitulo().equalsIgnoreCase(titulo)
                    && tarefa.getProjeto() == projeto
                    && tarefa.getComponente() == componente) return tarefa;
        }
        throw new IllegalArgumentException("Tarefa não encontrada.");
    }

    // Reúne tarefas de projetos e tarefas independentes sem repetir o mesmo objeto.

    public List<Tarefa> listarTodas() {
        List<Tarefa> resultado = new ArrayList<>(tarefasIndependentes);
        for (Projeto projeto : projetos) {
            for (Tarefa tarefa : projeto.listarTarefas()) {
                if (!resultado.contains(tarefa)) resultado.add(tarefa);
            }
        }
        for (Componente componente : componentes) {
            for (modelo.Atividade atividade : componente.getAtividades()) {
                if (atividade instanceof Tarefa && !resultado.contains(atividade)) {
                    resultado.add((Tarefa) atividade);
                }
            }
        }
        return List.copyOf(resultado);
    }

    // Retorna tarefas associadas à disciplina informada.

    public List<Tarefa> filtrarPorDisciplina(Disciplina disciplina) {
        if (disciplina == null) throw new IllegalArgumentException("A disciplina não pode ser nula.");
        return filtrarPorComponente(disciplina);
    }

    // Retorna tarefas associadas ao componente informado.

    public List<Tarefa> filtrarPorComponente(Componente componente) {
        if (componente == null) throw new IllegalArgumentException("O componente não pode ser nulo.");
        List<Tarefa> resultado = new ArrayList<>();
        for (Tarefa tarefa : listarTodas()) if (tarefa.getComponente() == componente) resultado.add(tarefa);
        return List.copyOf(resultado);
    }

    // Retorna as tarefas vinculadas ao projeto informado.

    public List<Tarefa> filtrarPorProjeto(Projeto projeto) {
        if (projeto == null) throw new IllegalArgumentException("O projeto não pode ser nulo.");
        List<Tarefa> resultado = new ArrayList<>(projeto.listarTarefas());
        return List.copyOf(resultado);
    }

    // Filtra tarefas pelo status, depois de validar o valor.

    public List<Tarefa> filtrarPorStatus(String status) {
        Tarefa.validarStatus(status);
        List<Tarefa> resultado = new ArrayList<>();
        for (Tarefa tarefa : listarTodas()) if (tarefa.getStatus().equalsIgnoreCase(status)) resultado.add(tarefa);
        return List.copyOf(resultado);
    }

    // Filtra tarefas pela prioridade, depois de validar o valor.

    public List<Tarefa> filtrarPorPrioridade(String prioridade) {
        Tarefa.validarPrioridade(prioridade);
        List<Tarefa> resultado = new ArrayList<>();
        for (Tarefa tarefa : listarTodas()) if (tarefa.getPrioridade().equalsIgnoreCase(prioridade)) resultado.add(tarefa);
        return List.copyOf(resultado);
    }

    // Retorna tarefas com a data de entrega informada.

    public List<Tarefa> filtrarPorPrazo(LocalDate prazo) {
        if (prazo == null) throw new IllegalArgumentException("O prazo não pode ser nulo.");
        List<Tarefa> resultado = new ArrayList<>();
        for (Tarefa tarefa : listarTodas()) if (tarefa.getPrazoEntrega().equals(prazo)) resultado.add(tarefa);
        return List.copyOf(resultado);
    }

    // Retorna tarefas cujo prazo está dentro do intervalo informado.

    public List<Tarefa> filtrarPorPeriodo(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null || fim.isBefore(inicio)) throw new IllegalArgumentException("O período informado é inválido.");
        List<Tarefa> resultado = new ArrayList<>();
        for (Tarefa tarefa : listarTodas()) {
            LocalDate prazo = tarefa.getPrazoEntrega();
            if (!prazo.isBefore(inicio) && !prazo.isAfter(fim)) resultado.add(tarefa);
        }
        return List.copyOf(resultado);
    }

    // Confere os dados obrigatórios e os valores permitidos para a tarefa.

    private void validarDados(String titulo, String prioridade, String status, LocalDate prazo, Projeto projeto) {
        if (titulo == null || titulo.isBlank() || prazo == null) throw new IllegalArgumentException("Título e prazo da tarefa são obrigatórios.");
        if (projeto != null && prazo.isAfter(projeto.getPrazoFinal())) throw new IllegalArgumentException("O prazo da tarefa ultrapassa o prazo final do projeto.");
        Tarefa.validarPrioridade(prioridade);
        Tarefa.validarStatus(status);
    }

    // Impede títulos repetidos entre as tarefas de um mesmo projeto.

    private void verificarTitulo(Projeto projeto, Tarefa tarefa, String titulo) {
        for (Tarefa atual : projeto.listarTarefas()) {
            if (atual != tarefa && atual.getTitulo().equalsIgnoreCase(titulo)) throw new IllegalArgumentException("Já existe uma tarefa com esse título no projeto.");
        }
    }

    // Confere se a tarefa independente está realmente registrada no componente.

    private boolean tarefaIndependenteCadastrada(Tarefa tarefa) {
        return tarefa != null && tarefa.getProjeto() == null
                && tarefa.getComponente() != null
                && componentes.contains(tarefa.getComponente())
                && tarefa.getComponente().getAtividades().contains(tarefa);
    }

    // Impede títulos repetidos entre tarefas independentes do mesmo componente.

    private void verificarTituloIndependente(Tarefa tarefa, String titulo) {
        for (Tarefa atual : tarefasIndependentes) {
            if (atual != tarefa && atual.getComponente() == tarefa.getComponente()
                    && atual.getTitulo().equalsIgnoreCase(titulo)) {
                throw new IllegalArgumentException("Já existe uma tarefa com esse título neste componente.");
            }
        }
    }
}

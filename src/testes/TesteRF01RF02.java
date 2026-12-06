package testes;

import modelo.*;
import gerenciamento.*;
import excecoes.*;

import java.time.LocalDate;

public class TesteRF01RF02 {

    private static int aprovados = 0;
    private static int reprovados = 0;

    @FunctionalInterface
    interface Acao {
        void executar() throws Exception;
    }

    private static void verificar(boolean condicao, String descricao) {
        if (condicao) {
            System.out.println("[PASSOU] " + descricao);
            aprovados++;
        } else {
            System.out.println("[FALHOU] " + descricao);
            reprovados++;
        }
    }

    private static void esperarExcecao(
            Class<? extends Exception> tipo,
            Acao acao,
            String descricao) {

        try {
            acao.executar();
            verificar(false, descricao);

        } catch (Exception erro) {
            verificar(tipo.isInstance(erro), descricao);
        }
    }

    public static void main(String[] args) throws Exception {

        System.out.println("================================");
        System.out.println(" TESTES RF01 E RF02 - SPRINTWISE");
        System.out.println("================================");

        LocalDate hoje = LocalDate.of(2026, 12, 5);
        LocalDate prazo = hoje.plusDays(10);

        // =====================================
        // RF01 - DISCIPLINAS
        // =====================================

        System.out.println("\n--- TESTES DE DISCIPLINAS ---");

        DisciplinaManager disciplinaManager =
                new DisciplinaManager();

        Disciplina disciplina = new Disciplina(
                "Programação Orientada a Objetos",
                "Professor A",
                "TI0142");

        disciplinaManager.cadastrarDisciplina(disciplina);

        verificar(
                disciplinaManager.listarDisciplinas().size() == 1,
                "Cadastrar e listar disciplina");

        verificar(
                disciplinaManager.buscarDisciplina("TI0142") == disciplina,
                "Buscar disciplina pelo código");

        esperarExcecao(
                DisciplinaDuplicadaException.class,
                () -> disciplinaManager.cadastrarDisciplina(
                        new Disciplina("Outra disciplina", "Professor B", "TI0142")),
                "Impedir cadastro de código duplicado");

        disciplinaManager.editarDisciplina(
                "TI0142",
                "POO",
                "Professor C",
                "TI0142");

        verificar(
                disciplina.getNome().equals("POO"),
                "Editar disciplina");

        // =====================================
        // RF02 - PROJETOS
        // =====================================

        System.out.println("\n--- TESTES DE PROJETOS ---");

        ProjetoManager projetoManager = new ProjetoManager();

        Projeto projeto = new Projeto(
                "SprintWise",
                "Organizador acadêmico",
                prazo,
                hoje,
                disciplina);

        projetoManager.cadastrarProjeto(projeto);

        verificar(
                projetoManager.listarProjetos().size() == 1,
                "Cadastrar e listar projeto");

        verificar(
                disciplina.getAtividades().contains(projeto),
                "Associar projeto ao componente");

        esperarExcecao(
                ProjetoDuplicadoException.class,
                () -> projetoManager.cadastrarProjeto(
                        new Projeto("SprintWise", "Outro projeto",
                                prazo, hoje, null)),
                "Impedir cadastro de projeto duplicado");

        esperarExcecao(
                IllegalArgumentException.class,
                () -> new Projeto("Projeto inválido", "Descrição",
                        hoje.minusDays(1), hoje, null),
                "Impedir prazo final anterior à criação");

        // =====================================
        // RF02 - TAREFAS
        // =====================================

        System.out.println("\n--- TESTES DE TAREFAS ---");

        TarefaManager tarefaManager = new TarefaManager();

        Tarefa tarefa = new Tarefa(
                "Implementar cadastro",
                "Criar método de cadastro",
                hoje.plusDays(5),
                "Média",
                "Pendente",
                projeto,
                null);

        tarefaManager.cadastrarTarefa(tarefa);

        verificar(
                tarefaManager.listarTarefas().size() == 1,
                "Cadastrar e listar tarefa");

        verificar(
                tarefa.getComponente() == disciplina,
                "Herdar componente do projeto");

        verificar(
                projeto.listarTarefas().contains(tarefa),
                "Associar tarefa ao projeto");

        verificar(
                tarefaManager.filtrarPorProjeto(projeto).size() == 1,
                "Filtrar tarefas por projeto");

        verificar(
                tarefaManager.filtrarPorDisciplina(disciplina).size() == 1,
                "Filtrar tarefas por disciplina");

        verificar(
                tarefaManager.filtrarPorStatus("Pendente").size() == 1,
                "Filtrar tarefas por status");

        verificar(
                tarefaManager.filtrarPorPrioridade("Média").size() == 1,
                "Filtrar tarefas por prioridade");

        verificar(
                tarefaManager.filtrarPorPrazo(hoje.plusDays(5)).size() == 1,
                "Filtrar tarefas por prazo");

        verificar(
                tarefaManager.filtrarPorPeriodo(hoje, prazo).size() == 1,
                "Filtrar tarefas por período");

        esperarExcecao(
                TarefaDuplicadaException.class,
                () -> tarefaManager.cadastrarTarefa(
                        new Tarefa("Implementar cadastro", "Duplicada",
                                hoje.plusDays(3), "Alta", "Pendente",
                                projeto, null)),
                "Impedir tarefas duplicadas no mesmo projeto");

        esperarExcecao(
                IllegalArgumentException.class,
                () -> new Tarefa("Tarefa inválida", "Descrição",
                        hoje.plusDays(15), "Alta", "Pendente",
                        projeto, null),
                "Impedir prazo de tarefa maior que o prazo do projeto");

        esperarExcecao(
                IllegalArgumentException.class,
                () -> new Tarefa("Tarefa inválida", "Descrição",
                        hoje, "Alta", "Inválido",
                        null, disciplina),
                "Impedir status inválido");

        esperarExcecao(
                IllegalArgumentException.class,
                () -> new Tarefa("Tarefa solta", "Descrição",
                        hoje, "Alta", "Pendente",
                        null, null),
                "Impedir tarefa sem projeto ou componente");

        // =====================================
        // EDIÇÃO E INTEGRIDADE
        // =====================================

        System.out.println("\n--- TESTES DE EDIÇÃO E INTEGRIDADE ---");

        tarefaManager.editarTarefa(
                "Implementar cadastro",
                projeto,
                disciplina,
                "Implementar cadastro atualizado",
                "Descrição atualizada",
                hoje.plusDays(4),
                "Alta",
                "Em andamento");

        verificar(
                tarefa.getTitulo().equals("Implementar cadastro atualizado"),
                "Editar título da tarefa");

        verificar(
                tarefa.getStatus().equals("Em andamento"),
                "Editar status da tarefa");

        verificar(
                tarefaManager.filtrarPorStatus("Em andamento").size() == 1,
                "Atualizar resultado dos filtros após edição");

        esperarExcecao(
                ProjetoComTarefasException.class,
                () -> projetoManager.removerProjeto(projeto),
                "Impedir remoção de projeto com tarefas");

        esperarExcecao(
                DisciplinaComAtividadesException.class,
                () -> disciplinaManager.removerDisciplina("TI0142"),
                "Impedir remoção de disciplina com atividades");

        tarefaManager.removerTarefa(
                "Implementar cadastro atualizado",
                projeto,
                disciplina);

        verificar(
                tarefaManager.listarTarefas().isEmpty(),
                "Remover tarefa");

        verificar(
                projeto.listarTarefas().isEmpty(),
                "Remover tarefa da lista do projeto");

        projetoManager.removerProjeto(projeto);

        verificar(
                projetoManager.listarProjetos().isEmpty(),
                "Remover projeto sem tarefas");

        disciplinaManager.removerDisciplina("TI0142");

        verificar(
                disciplinaManager.listarDisciplinas().isEmpty(),
                "Remover disciplina sem atividades");

        // =====================================
        // COMPONENTES EXTRACURRICULARES
        // =====================================

        System.out.println("\n--- TESTES DE EXTRACURRICULARES ---");

        ExtracurricularManager extracurricularManager =
                new ExtracurricularManager();

        Extracurricular extracurricular = new Extracurricular(
                "Iniciação científica",
                "Atividade de pesquisa");

        extracurricularManager.cadastrarExtracurricular(extracurricular);

        verificar(
                extracurricularManager.listarExtracurriculares().size() == 1,
                "Cadastrar extracurricular");

        verificar(
                extracurricularManager.buscarExtracurricular(
                        "Iniciação científica") == extracurricular,
                "Buscar extracurricular");

        extracurricularManager.editarExtracurricular(
                "Iniciação científica",
                "Pesquisa",
                "Projeto de pesquisa");

        verificar(
                extracurricular.getNome().equals("Pesquisa"),
                "Editar extracurricular");

        Tarefa tarefaExtra = new Tarefa(
                "Ler artigo",
                "Estudar artigo científico",
                hoje.plusDays(2),
                "Baixa",
                "Pendente",
                null,
                extracurricular);

        tarefaManager.cadastrarTarefa(tarefaExtra);

        verificar(
                tarefaExtra.getComponente() == extracurricular,
                "Associar tarefa independente a extracurricular");

        esperarExcecao(
                DisciplinaComAtividadesException.class,
                () -> extracurricularManager.removerExtracurricular("Pesquisa"),
                "Impedir remoção de extracurricular com atividades");

        tarefaManager.removerTarefa(
                "Ler artigo",
                null,
                extracurricular);

        extracurricularManager.removerExtracurricular("Pesquisa");

        verificar(
                extracurricularManager.listarExtracurriculares().isEmpty(),
                "Remover extracurricular sem atividades");

        
        // =====================================
        // PROJETO SEM COMPONENTE
        // =====================================

        System.out.println("\n--- TESTES DE PROJETO SEM COMPONENTE ---");

        Projeto projetoIndependente = new Projeto(
                "Projeto pessoal",
                "Projeto sem disciplina ou extracurricular",
                prazo,
                hoje,
                null);

        projetoManager.cadastrarProjeto(projetoIndependente);

        verificar(
                projetoIndependente.getComponente() == null,
                "Permitir projeto sem componente");

        Tarefa tarefaProjetoIndependente = new Tarefa(
                "Organizar pesquisa",
                "Separar materiais",
                hoje.plusDays(3),
                "Média",
                "Pendente",
                projetoIndependente,
                null);

        tarefaManager.cadastrarTarefa(tarefaProjetoIndependente);

        verificar(
                tarefaProjetoIndependente.getComponente() == null,
                "Permitir tarefa de projeto sem componente");

        verificar(
                projetoIndependente.listarTarefas().contains(
                        tarefaProjetoIndependente),
                "Associar tarefa ao projeto mesmo sem componente");

        verificar(
                tarefaManager.filtrarPorProjeto(
                        projetoIndependente).size() == 1,
                "Filtrar tarefa de projeto sem componente");

        tarefaManager.removerTarefa(
                "Organizar pesquisa",
                projetoIndependente,
                null);

        projetoManager.removerProjeto(projetoIndependente);

        verificar(
                projetoManager.listarProjetos().isEmpty(),
                "Remover projeto sem componente após remover suas tarefas");

        // =====================================
        // RESULTADO FINAL
        // =====================================

        System.out.println("\n================================");
        System.out.println(" RESULTADO DOS TESTES");
        System.out.println("================================");

        System.out.println("Aprovados: " + aprovados);
        System.out.println("Reprovados: " + reprovados);
        System.out.println("Total: " + (aprovados + reprovados));

        if (reprovados > 0) {
            throw new AssertionError(
                    "Existem testes que falharam.");
        }

        System.out.println("\nTODOS OS TESTES PASSARAM!");
    }
}

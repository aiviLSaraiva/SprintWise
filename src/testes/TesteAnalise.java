package testes;

import java.time.LocalDate;
import java.util.List;

import analise.AnalisadorProgresso;
import analise.AnalisadorRisco;
import analise.NivelRisco;
import modelo.Disciplina;
import modelo.Projeto;
import modelo.Tarefa;

// Testa os cálculos de progresso e as regras de classificação de risco dos projetos.
public class TesteAnalise {

// Monta projetos de teste com a quantidade e os status de tarefas recebidos.
    private static Projeto criarProjeto(Disciplina disciplina, LocalDate hoje,
                                        String titulo, int dias, String... status) {
        LocalDate prazoFinal = hoje.plusDays(dias);
        Projeto projeto = new Projeto(titulo, "", prazoFinal,
                hoje.minusDays(10), disciplina);
        LocalDate prazoTarefa = dias > 0 ? prazoFinal.minusDays(1) : prazoFinal;

        for (int i = 0; i < status.length; i++) {
            Tarefa tarefa = new Tarefa("Tarefa " + i, "", prazoTarefa,
                    "Média", status[i], disciplina, projeto);
            projeto.adicionarTarefa(tarefa);
        }
        return projeto;
    }

// Executa os cenários de teste e interrompe com AssertionError quando algum resultado está incorreto.
    public static void main(String[] args) {
        LocalDate hoje = LocalDate.of(2026, 12, 6);
        Disciplina disciplina = new Disciplina("POO", "Professor", "POO1");
        AnalisadorProgresso progresso = new AnalisadorProgresso();
        AnalisadorRisco risco = new AnalisadorRisco();

        // Verifica o comportamento de um projeto sem tarefas.
        Projeto vazio = criarProjeto(disciplina, hoje, "Vazio", 20);
        if (progresso.percentualConclusao(vazio) != 0.0) {
            throw new AssertionError("Projeto sem tarefas deveria ter 0% de progresso.");
        }

        // Confere o percentual de conclusão e se ele muda quando o status de uma tarefa é atualizado.
        Projeto parcial = criarProjeto(disciplina, hoje, "Parcial", 20,
                "Concluída", "Pendente", "Pendente", "Em andamento");
        if (progresso.totalTarefas(parcial) != 4
                || progresso.tarefasConcluidas(parcial) != 1
                || progresso.percentualConclusao(parcial) != 25.0) {
            throw new AssertionError("Cálculo de progresso parcial incorreto.");
        }
        parcial.listarTarefas().get(1).setStatus("Concluída");
        if (progresso.percentualConclusao(parcial) != 50.0) {
            throw new AssertionError("O progresso não acompanhou a mudança de status.");
        }

        // Verifica o caso em que todas as tarefas já foram concluídas.
        Projeto completo = criarProjeto(disciplina, hoje, "Completo", 20,
                "Concluída", "Concluída");
        if (progresso.percentualConclusao(completo) != 100.0
                || !progresso.projetoConcluido(completo)) {
            throw new AssertionError("Projeto com todas as tarefas concluídas deveria ter 100%.");
        }

        // Prepara tarefas com prazos diferentes para testar atraso e proximidade do vencimento.
        Projeto base = criarProjeto(disciplina, hoje, "Base", 20);
        Tarefa atrasada = new Tarefa("Atrasada", "", hoje.minusDays(1),
                "Alta", "Pendente", disciplina, base);
        Tarefa venceHoje = new Tarefa("Hoje", "", hoje,
                "Média", "Pendente", disciplina, base);
        Tarefa venceEmTresDias = new Tarefa("Em três dias", "", hoje.plusDays(3),
                "Baixa", "Em andamento", disciplina, base);
        Tarefa venceEmQuatroDias = new Tarefa("Em quatro dias", "", hoje.plusDays(4),
                "Baixa", "Pendente", disciplina, base);
        Tarefa atrasadaConcluida = new Tarefa("Concluída", "", hoje.minusDays(2),
                "Alta", "Concluída", disciplina, base);

        if (!risco.tarefaAtrasada(atrasada, hoje)
                || risco.tarefaAtrasada(venceHoje, hoje)
                || risco.tarefaAtrasada(atrasadaConcluida, hoje)) {
            throw new AssertionError("Identificação de tarefas atrasadas incorreta.");
        }
        if (!risco.tarefaProxima(venceHoje, hoje)
                || !risco.tarefaProxima(venceEmTresDias, hoje)
                || risco.tarefaProxima(venceEmQuatroDias, hoje)
                || risco.tarefaProxima(atrasada, hoje)
                || risco.tarefaProxima(atrasadaConcluida, hoje)) {
            throw new AssertionError("Identificação de tarefas próximas incorreta.");
        }
        if (!risco.tarefasAtrasadas(List.of(atrasada, venceHoje, atrasadaConcluida), hoje)
                    .equals(List.of(atrasada))
                || !risco.tarefasProximas(List.of(venceEmQuatroDias, venceEmTresDias, venceHoje), hoje)
                    .equals(List.of(venceHoje, venceEmTresDias))) {
            throw new AssertionError("Listagem de tarefas atrasadas ou próximas incorreta.");
        }

        // Compara projetos com diferentes prazos e quantidades de tarefas pendentes.
        Projeto riscoAlto = criarProjeto(disciplina, hoje, "Alto", 3,
                "Pendente", "Pendente", "Concluída");
        Projeto riscoMedio = criarProjeto(disciplina, hoje, "Médio", 3,
                "Pendente", "Concluída");
        Projeto riscoMedioSeteDias = criarProjeto(disciplina, hoje, "Médio 7 dias", 7,
                "Pendente");
        Projeto riscoBaixo = criarProjeto(disciplina, hoje, "Baixo", 8,
                "Pendente");
        Projeto concluidoPertoDoPrazo = criarProjeto(disciplina, hoje, "Concluído", 2,
                "Concluída", "Concluída");

        if (risco.classificar(riscoAlto, hoje).getNivel() != NivelRisco.ALTO
                || risco.classificar(riscoMedio, hoje).getNivel() != NivelRisco.MEDIO
                || risco.classificar(riscoMedioSeteDias, hoje).getNivel() != NivelRisco.MEDIO
                || risco.classificar(riscoBaixo, hoje).getNivel() != NivelRisco.BAIXO
                || risco.classificar(concluidoPertoDoPrazo, hoje).getNivel() != NivelRisco.SEM_RISCO) {
            throw new AssertionError("Classificação de risco por prazo e tarefas incorreta.");
        }

        // Testa a classificação de risco quando o projeto ainda não possui tarefas.
        Projeto semTarefasAlto = criarProjeto(disciplina, hoje, "Sem tarefas alto", 3);
        Projeto semTarefasMedio = criarProjeto(disciplina, hoje, "Sem tarefas médio", 4);
        Projeto semTarefasBaixo = criarProjeto(disciplina, hoje, "Sem tarefas baixo", 8);
        Projeto semTarefasVencido = criarProjeto(disciplina, hoje, "Sem tarefas vencido", -1);
        if (risco.classificar(semTarefasAlto, hoje).getNivel() != NivelRisco.ALTO
                || risco.classificar(semTarefasMedio, hoje).getNivel() != NivelRisco.MEDIO
                || risco.classificar(semTarefasBaixo, hoje).getNivel() != NivelRisco.BAIXO
                || risco.classificar(semTarefasVencido, hoje).getNivel() != NivelRisco.ALTO
                || risco.classificar(semTarefasMedio, hoje).getMotivos().isEmpty()) {
            throw new AssertionError("Classificação ou justificativa de projeto sem tarefas incorreta.");
        }

        // Confere se a classificação é recalculada quando o prazo do projeto muda.
        Projeto projetoDinamico = new Projeto("Dinâmico", "",
                hoje.plusDays(20), hoje.minusDays(10), disciplina);
        projetoDinamico.adicionarTarefa(new Tarefa("Dinâmica 1", "", hoje.plusDays(2),
                "Média", "Pendente", disciplina, projetoDinamico));
        projetoDinamico.adicionarTarefa(new Tarefa("Dinâmica 2", "", hoje.plusDays(2),
                "Média", "Pendente", disciplina, projetoDinamico));
        if (risco.classificar(projetoDinamico, hoje).getNivel() != NivelRisco.BAIXO) {
            throw new AssertionError("Classificação inicial do projeto deveria ser baixa.");
        }
        projetoDinamico.setPrazoFinal(hoje.plusDays(3));
        if (risco.classificar(projetoDinamico, hoje).getNivel() != NivelRisco.ALTO) {
            throw new AssertionError("O risco não foi recalculado após alterar o prazo.");
        }

        // Verifica se a lista de projetos que precisam de atenção vem na ordem esperada.
        List<Projeto> atencao = risco.projetosQueDemandamAtencao(
                List.of(riscoMedio, riscoBaixo, riscoAlto, completo), hoje);
        if (!atencao.equals(List.of(riscoAlto, riscoMedio))) {
            throw new AssertionError("Projetos que precisam de atenção não foram ordenados corretamente.");
        }

        System.out.println("Testes de progresso e risco aprovados.");
    }
}

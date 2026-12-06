package testes;

import java.time.LocalDate;

import analise.AnalisadorProgresso;
import analise.AnalisadorRisco;
import analise.NivelRisco;
import modelo.Disciplina;
import modelo.Projeto;
import modelo.Tarefa;

public class TesteAnalise {

    public static void main(String[] args) {
        LocalDate hoje = LocalDate.of(2026, 12, 6);
        Disciplina disciplina = new Disciplina("POO", "Professor", "POO1");
        Projeto projeto = new Projeto("SprintWise", "Projeto da disciplina",
                hoje.plusDays(3), hoje.minusDays(10), disciplina);

        Tarefa concluida = new Tarefa("Tela", "Criar tela",
                hoje.plusDays(2), "Alta", "Concluída", disciplina, projeto);
        Tarefa pendente = new Tarefa("Teste", "Testar tela",
                hoje.minusDays(1), "Média", "Pendente", disciplina, projeto);
        projeto.adicionarTarefa(concluida);
        projeto.adicionarTarefa(pendente);

        AnalisadorProgresso progresso = new AnalisadorProgresso();
        AnalisadorRisco risco = new AnalisadorRisco();

        if (progresso.totalTarefas(projeto) != 2
                || progresso.tarefasConcluidas(projeto) != 1
                || progresso.percentualConclusao(projeto) != 50.0) {
            throw new AssertionError("Cálculo de progresso incorreto.");
        }

        if (!risco.tarefaAtrasada(pendente, hoje)
                || risco.tarefaAtrasada(concluida, hoje)) {
            throw new AssertionError("Identificação de tarefa atrasada incorreta.");
        }

        if (risco.classificar(projeto, hoje).getNivel() != NivelRisco.ALTO) {
            throw new AssertionError("Classificação de risco incorreta.");
        }

        Projeto semTarefas = new Projeto("Projeto vazio", "",
                hoje.plusDays(5), hoje.minusDays(2), disciplina);
        if (risco.classificar(semTarefas, hoje).getNivel() != NivelRisco.MEDIO
                || progresso.percentualConclusao(semTarefas) != 0.0) {
            throw new AssertionError("Projeto sem tarefas deveria ter risco médio e 0%.");
        }

        Projeto tranquilo = new Projeto("Projeto tranquilo", "",
                hoje.plusDays(20), hoje.minusDays(2), disciplina);
        Tarefa tarefaTranquila = new Tarefa("Outra tarefa", "",
                hoje.plusDays(10), "Baixa", "Pendente", disciplina, tranquilo);
        tranquilo.adicionarTarefa(tarefaTranquila);
        if (risco.classificar(tranquilo, hoje).getNivel() != NivelRisco.BAIXO
                || risco.tarefaProxima(tarefaTranquila, hoje)) {
            throw new AssertionError("Classificação de baixo risco incorreta.");
        }

        Projeto finalizado = new Projeto("Projeto finalizado", "",
                hoje.minusDays(2), hoje.minusDays(10), disciplina);
        Tarefa tarefaFinalizada = new Tarefa("Tarefa pronta", "",
                hoje.minusDays(3), "Alta", "Concluída", disciplina, finalizado);
        finalizado.adicionarTarefa(tarefaFinalizada);
        if (risco.classificar(finalizado, hoje).getNivel() != NivelRisco.SEM_RISCO) {
            throw new AssertionError("Projeto concluído deveria ficar sem risco.");
        }

        System.out.println("Testes de progresso e risco aprovados.");
    }
}

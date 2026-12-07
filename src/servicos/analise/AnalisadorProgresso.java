package analise;

import modelo.Projeto;
import modelo.Tarefa;

import java.util.List;

// Sem estado: o resultado é calculado sempre que for pedido, então
// acompanha automaticamente qualquer mudança de status das tarefas.
// Calcula o andamento dos projetos a partir dos status das tarefas, sem guardar resultados antigos.
public class AnalisadorProgresso {

    // Verifica se o status da tarefa é Concluída.

    public static boolean tarefaConcluida(Tarefa tarefa) {
        return tarefa.getStatus().equalsIgnoreCase("Concluída");
    }

    // Retorna quantas tarefas estão associadas ao projeto.

    public int totalTarefas(Projeto projeto) {
        validar(projeto);
        return projeto.listarTarefas().size();
    }

    // Conta quantas tarefas do projeto foram concluídas.

    public int tarefasConcluidas(Projeto projeto) {
        validar(projeto);

        int concluidas = 0;
        for (Tarefa tarefa : projeto.listarTarefas()) {
            if (tarefaConcluida(tarefa)) {
                concluidas++;
            }
        }
        return concluidas;
    }

    // RN05: (concluídas / total) * 100; projeto sem tarefas = 0%.
    // Calcula a porcentagem de tarefas concluídas; projeto sem tarefas fica com 0%.
    public double percentualConclusao(Projeto projeto) {
        int total = totalTarefas(projeto);

        if (total == 0) {
            return 0.0;
        }

        return tarefasConcluidas(projeto) * 100.0 / total;
    }

    // Texto para exibir o progresso nos menus e relatórios.
    // Ex.: "25% (1 de 4 tarefas concluídas)" ou
    //      "0% (nenhuma tarefa associada a este projeto)".
    // Monta um texto com a porcentagem e a quantidade de tarefas concluídas.
    public String descreverProgresso(Projeto projeto) {
        int total = totalTarefas(projeto);

        if (total == 0) {
            return "0% (nenhuma tarefa associada a este projeto)";
        }

        int concluidas = tarefasConcluidas(projeto);
        double percentual = concluidas * 100.0 / total;

        return String.format("%.0f%% (%d de %d tarefas concluídas)",
            percentual, concluidas, total);
    }

    // Projeto concluído: tem ao menos uma tarefa e todas estão concluídas.
    // Verifica se o projeto tem tarefas e se todas foram concluídas.
    public boolean projetoConcluido(Projeto projeto) {
        int total = totalTarefas(projeto);
        return total > 0 && tarefasConcluidas(projeto) == total;
    }

    // Impede que os cálculos sejam feitos com um projeto nulo.

    private void validar(Projeto projeto) {
        if (projeto == null) {
            throw new IllegalArgumentException(
                "O projeto não pode ser nulo.");
        }
    }
}

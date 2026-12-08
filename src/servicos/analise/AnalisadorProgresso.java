package analise;

import modelo.Projeto;
import modelo.Tarefa;
import java.util.List;

// Sem estado: o resultado é calculado sempre que for pedido, então
// acompanha automaticamente qualquer mudança de status das tarefas
public class AnalisadorProgresso {

    // diz se a tarefa esta concluida, comparando o status com o texto concluido
    public static boolean tarefaConcluida(Tarefa tarefa) {
        return tarefa.getStatus().equalsIgnoreCase("Concluída");
    }

    //valida o projeto e devolve o tamanho da lista de tarefas dele
    public int totalTarefas(Projeto projeto) {
        validar(projeto);
        return projeto.listarTarefas().size();
    }

    //contador que retorna o numero de tarefas concluidas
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
    public String descreverProgresso(Projeto projeto) {
        int total = totalTarefas(projeto);

        if (total == 0) {
            return "0% (nenhuma tarefa associada a este projeto)";
        }

        int concluidas = tarefasConcluidas(projeto);
        double percentual = percentualConclusao(projeto);

        return String.format("%.0f%% (%d de %d tarefas concluídas)",
            percentual, concluidas, total);
    }

    // projeto concluido: tem ao menos uma tarefa e todas estao concluidas
    public boolean projetoConcluido(Projeto projeto) {
        int total = totalTarefas(projeto);
        return total > 0 && tarefasConcluidas(projeto) == total;
    }

    private void validar(Projeto projeto) {
        if (projeto == null) {
            throw new IllegalArgumentException(
                "O projeto não pode ser nulo.");
        }
    }
}


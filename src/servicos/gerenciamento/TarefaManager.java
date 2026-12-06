package gerenciamento;

import excecoes.*;
import modelo.*;

import java.util.List;
import java.util.ArrayList;

public class TarefaManager {

    private List<Tarefa> tarefas;

    public TarefaManager() {
        this.tarefas = new ArrayList<>();
    }
    public void cadastrarTarefa(Tarefa nova)
            throws TarefaDuplicadaException,
            AtividadeDuplicadaException {

        if (nova == null) {
            throw new IllegalArgumentException(
                    "A tarefa não pode ser nula.");
        }

        for (Tarefa tarefa : tarefas) {
            if (tarefa.getTitulo().equalsIgnoreCase(nova.getTitulo())
                    && tarefa.getProjeto() == nova.getProjeto()
                    && tarefa.getComponente() == nova.getComponente()) {

                throw new TarefaDuplicadaException(
                        "Já existe uma tarefa com esse título neste contexto.");
            }
        }
        if (nova.getProjeto() != null) {
            nova.getProjeto().adicionarTarefa(nova);
        } else {
            nova.getComponente().adicionarAtividade(nova);
        }

        this.tarefas.add(nova);
    }
}


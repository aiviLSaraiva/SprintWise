package testes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import gerenciamento.DisciplinaManager;
import gerenciamento.EventoManager;
import gerenciamento.ProjetoManager;
import gerenciamento.TarefaManager;
import modelo.Disciplina;
import modelo.Evento;
import modelo.Projeto;
import modelo.Tarefa;

public class TesteGerenciadores {

    public static void main(String[] args) {
        List<Disciplina> disciplinas = new ArrayList<>();
        List<Projeto> projetos = new ArrayList<>();
        List<Evento> eventos = new ArrayList<>();

        DisciplinaManager disciplinasManager = new DisciplinaManager(disciplinas);
        ProjetoManager projetosManager = new ProjetoManager(projetos);
        TarefaManager tarefasManager = new TarefaManager(projetos);
        EventoManager eventosManager = new EventoManager(eventos);

        Disciplina poo = new Disciplina("POO", "Professor A", "POO1");
        disciplinasManager.cadastrar(poo);
        disciplinasManager.editar(poo, "Programação Orientada a Objetos", "Professor B", "POO1");

        LocalDate hoje = LocalDate.of(2026, 12, 6);
        Projeto projeto = new Projeto("SprintWise", "Projeto da disciplina",
                hoje.plusDays(20), hoje, poo);
        projetosManager.cadastrar(projeto);

        Tarefa tarefa = new Tarefa("Interface", "Criar telas",
                hoje.plusDays(5), "Alta", "Pendente", poo, projeto);
        tarefasManager.cadastrar(projeto, tarefa);
        tarefasManager.editar(projeto, tarefa, "Interface Swing", "Finalizar telas",
                hoje.plusDays(6), "Média", "Em andamento");

        if (projetos.size() != 1 || projeto.listarTarefas().size() != 1
                || !poo.getAtividades().contains(tarefa)) {
            throw new AssertionError("Cadastro ou edição de tarefa falhou.");
        }

        Evento evento = new Evento("Apresentação", "Entrega do projeto",
                hoje.plusDays(3), LocalTime.of(10, 0), poo);
        eventosManager.cadastrar(evento);
        if (eventosManager.listarProximos(hoje, 5).size() != 1) {
            throw new AssertionError("Consulta de próximos eventos falhou.");
        }
        eventosManager.editar(evento, "Apresentação final", "Entrega final",
                hoje.plusDays(4), LocalTime.of(11, 0));
        eventosManager.remover(evento);

        tarefasManager.remover(projeto, tarefa);
        if (!projeto.listarTarefas().isEmpty() || poo.getAtividades().contains(tarefa)) {
            throw new AssertionError("Remoção de tarefa deixou associação pendente.");
        }

        Projeto projetoComTarefa = new Projeto("Outro projeto", "",
                hoje.plusDays(10), hoje, poo);
        projetosManager.cadastrar(projetoComTarefa);
        Tarefa tarefaVinculada = new Tarefa("Relatório", "",
                hoje.plusDays(4), "Baixa", "Pendente", poo, projetoComTarefa);
        tarefasManager.cadastrar(projetoComTarefa, tarefaVinculada);
        projetosManager.remover(projetoComTarefa);

        if (projetos.contains(projetoComTarefa)
                || poo.getAtividades().contains(projetoComTarefa)
                || poo.getAtividades().contains(tarefaVinculada)) {
            throw new AssertionError("Exclusão de projeto não removeu suas associações.");
        }

        boolean bloqueouExclusao = false;
        try {
            disciplinasManager.remover(poo);
        } catch (IllegalArgumentException esperado) {
            bloqueouExclusao = true;
        }
        if (!bloqueouExclusao) {
            throw new AssertionError("Disciplina com atividades deveria ser protegida.");
        }

        projetosManager.remover(projeto);
        disciplinasManager.remover(poo);
        if (!disciplinas.isEmpty() || !projetos.isEmpty() || !eventos.isEmpty()) {
            throw new AssertionError("As listas não foram limpas corretamente.");
        }

        System.out.println("Testes dos gerenciadores aprovados.");
    }
}

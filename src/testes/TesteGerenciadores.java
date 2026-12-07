package testes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import gerenciamento.DisciplinaManager;
import gerenciamento.EventoManager;
import gerenciamento.ExtracurricularManager;
import gerenciamento.ProjetoManager;
import gerenciamento.TarefaManager;
import modelo.Disciplina;
import modelo.Componente;
import modelo.Evento;
import modelo.Extracurricular;
import modelo.Projeto;
import modelo.Prova;
import modelo.TipoEvento;
import modelo.Tarefa;

// Testa as operações dos gerenciadores: cadastro, edição, busca, filtros, associações e remoções.
public class TesteGerenciadores {

// Executa os testes dos gerenciadores usando listas temporárias em memória.
    public static void main(String[] args) {
        // Cria as listas que simulam os dados armazenados pelo sistema.
        List<Disciplina> disciplinas = new ArrayList<>();
        List<Projeto> projetos = new ArrayList<>();
        List<Evento> eventos = new ArrayList<>();
        List<Componente> componentes = new ArrayList<>();

        DisciplinaManager disciplinasManager = new DisciplinaManager(disciplinas);
        ProjetoManager projetosManager = new ProjetoManager(projetos);
        TarefaManager tarefasManager = new TarefaManager(projetos, componentes);
        EventoManager eventosManager = new EventoManager(eventos, componentes);

        // Confere que o professor pode ficar vazio e que a disciplina pode ser removida sem atividades.
        Disciplina semProfessor = new Disciplina("Cálculo", "", "CALC1");
        disciplinasManager.cadastrar(semProfessor);
        if (!semProfessor.getProfessor().isEmpty()) throw new AssertionError("Professor opcional deveria ser aceito.");
        disciplinasManager.remover(semProfessor);

        // Testa cadastro, busca e edição de uma disciplina.
        Disciplina poo = new Disciplina("POO", "Professor A", "POO1");
        disciplinasManager.cadastrar(poo);
        componentes.add(poo);
        if (disciplinasManager.buscar("POO1") != poo) throw new AssertionError("Busca de disciplina falhou.");
        disciplinasManager.editar(poo, "Programação Orientada a Objetos", "Professor B", "POO1");

        // Usa uma data fixa para que os testes de prazo tenham resultados previsíveis.
        LocalDate hoje = LocalDate.of(2026, 12, 6);
        Projeto projeto = new Projeto("SprintWise", "Projeto da disciplina",
                hoje.plusDays(20), hoje, poo);
        projetosManager.cadastrar(projeto);
        if (projetosManager.buscar("SprintWise") != projeto) throw new AssertionError("Busca de projeto falhou.");

        // Testa o cadastro, a busca, a edição e os filtros de tarefas.
        Tarefa tarefa = new Tarefa("Interface", "Criar telas",
                hoje.plusDays(5), "Alta", "Pendente", poo, projeto);
        tarefasManager.cadastrar(projeto, tarefa);
        if (tarefasManager.buscar("Interface", projeto, poo) != tarefa) throw new AssertionError("Busca de tarefa falhou.");
        tarefasManager.editar(projeto, tarefa, "Interface Swing", "Finalizar telas",
                hoje.plusDays(6), "Média", "Em andamento");

        if (projetos.size() != 1 || projeto.listarTarefas().size() != 1
                || !poo.getAtividades().contains(tarefa)
                || tarefasManager.filtrarPorProjeto(projeto).size() != 1
                || tarefasManager.filtrarPorDisciplina(poo).size() != 1
                || tarefasManager.filtrarPorStatus("Em andamento").size() != 1
                || tarefasManager.filtrarPorPrioridade("Média").size() != 1
                || tarefasManager.filtrarPorPrazo(hoje.plusDays(6)).size() != 1
                || tarefasManager.filtrarPorPeriodo(hoje, hoje.plusDays(7)).size() != 1) {
            throw new AssertionError("Cadastro, edição ou filtros de tarefa falharam.");
        }

        // Verifica se o gerenciador impede eventos sem componente cadastrado.
        boolean bloqueouEventoSemComponente = false;
        try {
            eventosManager.cadastrar(new Evento("Sem vínculo", "", hoje.plusDays(1), null, null));
        } catch (IllegalArgumentException esperado) {
            bloqueouEventoSemComponente = true;
        }
        if (!bloqueouEventoSemComponente) throw new AssertionError("Evento sem componente deveria ser bloqueado.");

        boolean bloqueouComponenteNaoCadastrado = false;
        try {
            eventosManager.cadastrar(new Evento("Componente inválido", "", hoje.plusDays(1), null,
                    new Disciplina("Não cadastrada", "Professor", "NOVA")));
        } catch (IllegalArgumentException esperado) {
            bloqueouComponenteNaoCadastrado = true;
        }
        if (!bloqueouComponenteNaoCadastrado) throw new AssertionError("Evento em componente não cadastrado deveria ser bloqueado.");

        // Testa cadastro e consultas de eventos e provas.
        Evento evento = new Evento("Apresentação", "Entrega do projeto",
                hoje.plusDays(3), LocalTime.of(10, 0), poo);
        eventosManager.cadastrar(evento);
        Prova prova = new Prova("Prova de POO", "Avaliação",
                hoje.plusDays(2), LocalTime.of(8, 0), poo, "Herança");
        eventosManager.cadastrar(prova);
        if (eventosManager.listarProximos(hoje, 5).size() != 2
                || eventosManager.listarPorTipo(TipoEvento.PROVA).size() != 1
                || eventosManager.listarPorDisciplina(poo).size() != 2
                || eventosManager.listar().get(0) != prova
                || !poo.getAtividades().contains(evento)
                || !poo.getAtividades().contains(prova)) {
            throw new AssertionError("Consultas, ordem ou associações de eventos falharam.");
        }

        // Confere se títulos repetidos no mesmo componente são recusados.
        boolean bloqueouDuplicado = false;
        try {
            eventosManager.cadastrar(new Evento("apresentação", "",
                    hoje.plusDays(6), null, poo));
        } catch (IllegalArgumentException esperado) {
            bloqueouDuplicado = true;
        }
        if (!bloqueouDuplicado) {
            throw new AssertionError("Não deveria aceitar título duplicado no mesmo componente.");
        }

        boolean bloqueouEventoSemData = false;
        try {
            eventosManager.cadastrar(new Evento("Evento inválido", "",
                    null, null, poo));
        } catch (IllegalArgumentException esperado) {
            bloqueouEventoSemData = true;
        }
        if (!bloqueouEventoSemData) {
            throw new AssertionError("Não deveria aceitar evento sem data.");
        }

        boolean bloqueouProvaSemConteudo = false;
        try {
            new Prova("Prova inválida", "", hoje, null, poo, " ");
        } catch (IllegalArgumentException esperado) {
            bloqueouProvaSemConteudo = true;
        }
        if (!bloqueouProvaSemConteudo) {
            throw new AssertionError("Não deveria aceitar prova sem conteúdo.");
        }

        // Testa uma edição válida e garante que uma edição inválida não altere os dados.
        eventosManager.editar(evento, "Apresentação final", "Entrega final",
                hoje.plusDays(4), LocalTime.of(11, 0));
        boolean manteveEventoAposEdicaoInvalida = false;
        try {
            eventosManager.editar(evento, "Prova de POO", "Título duplicado",
                    hoje.plusDays(4), null);
        } catch (IllegalArgumentException esperado) {
            manteveEventoAposEdicaoInvalida =
                    evento.getTitulo().equals("Apresentação final");
        }
        if (!manteveEventoAposEdicaoInvalida) {
            throw new AssertionError("Edição inválida alterou o evento.");
        }

        int totalEventosAntes = eventos.size();
        boolean bloqueouEventoComTituloDeAtividade = false;
        try {
            eventosManager.cadastrar(new Evento("Interface Swing", "",
                    hoje.plusDays(7), null, poo));
        } catch (IllegalArgumentException esperado) {
            bloqueouEventoComTituloDeAtividade = true;
        }
        if (!bloqueouEventoComTituloDeAtividade || eventos.size() != totalEventosAntes) {
            throw new AssertionError("Cadastro inválido de evento deixou alteração parcial.");
        }

        int totalTarefasAntes = projeto.listarTarefas().size();
        boolean bloqueouTarefaComTituloDeEvento = false;
        try {
            Tarefa tarefaDuplicada = new Tarefa("Apresentação final", "",
                    hoje.plusDays(7), "Baixa", "Pendente", poo, projeto);
            tarefasManager.cadastrar(projeto, tarefaDuplicada);
        } catch (IllegalArgumentException esperado) {
            bloqueouTarefaComTituloDeEvento = true;
        }
        if (!bloqueouTarefaComTituloDeEvento
                || projeto.listarTarefas().size() != totalTarefasAntes) {
            throw new AssertionError("Cadastro inválido de tarefa deixou alteração parcial.");
        }

        // Verifica se a remoção também limpa as associações com o componente.
        eventosManager.remover(evento);
        eventosManager.remover(prova);
        if (poo.getAtividades().contains(evento) || poo.getAtividades().contains(prova)) {
            throw new AssertionError("Remoção de evento deixou associação na disciplina.");
        }

        tarefasManager.remover(projeto, tarefa);
        if (!projeto.listarTarefas().isEmpty() || poo.getAtividades().contains(tarefa)) {
            throw new AssertionError("Remoção de tarefa deixou associação pendente.");
        }

        // Confere se um projeto com tarefas não pode ser excluído antes de remover seus vínculos.
        Projeto projetoComTarefa = new Projeto("Outro projeto", "",
                hoje.plusDays(10), hoje, poo);
        projetosManager.cadastrar(projetoComTarefa);
        Tarefa tarefaVinculada = new Tarefa("Relatório", "",
                hoje.plusDays(4), "Baixa", "Pendente", poo, projetoComTarefa);
        tarefasManager.cadastrar(projetoComTarefa, tarefaVinculada);
        boolean bloqueouProjetoComTarefas = false;
        try {
            projetosManager.remover(projetoComTarefa);
        } catch (IllegalArgumentException esperado) {
            bloqueouProjetoComTarefas = true;
        }
        if (!bloqueouProjetoComTarefas) {
            throw new AssertionError("Não deveria excluir projeto com tarefas vinculadas.");
        }
        tarefasManager.remover(projetoComTarefa, tarefaVinculada);
        projetosManager.remover(projetoComTarefa);

        if (projetos.contains(projetoComTarefa)
                || poo.getAtividades().contains(projetoComTarefa)
                || poo.getAtividades().contains(tarefaVinculada)) {
            throw new AssertionError("A exclusão do projeto deixou associações pendentes.");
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

        // Testa tarefas independentes vinculadas a uma atividade extracurricular.
        List<Extracurricular> extras = new ArrayList<>();
        ExtracurricularManager extrasManager = new ExtracurricularManager(extras);
        Extracurricular pesquisa = new Extracurricular("Iniciação científica", "Pesquisa acadêmica");
        extrasManager.cadastrar(pesquisa);
        componentes.add(pesquisa);
        extrasManager.editar(pesquisa, "Pesquisa", "Projeto de pesquisa");
        Tarefa tarefaExtra = new Tarefa("Ler artigo", "Leitura",
                hoje.plusDays(2), "Baixa", "Pendente", pesquisa, null);
        tarefasManager.cadastrar(tarefaExtra);
        if (tarefasManager.filtrarPorComponente(pesquisa).size() != 1
                || !pesquisa.getAtividades().contains(tarefaExtra)) {
            throw new AssertionError("Tarefa extracurricular não foi associada ou filtrada.");
        }
        boolean bloqueouExtra = false;
        try {
            extrasManager.remover(pesquisa);
        } catch (IllegalArgumentException esperado) {
            bloqueouExtra = true;
        }
        if (!bloqueouExtra) throw new AssertionError("Não deveria excluir extracurricular com tarefa vinculada.");
        tarefasManager.editar(tarefaExtra, "Ler artigo atualizado", "Leitura revisada",
                hoje.plusDays(3), "Média", "Em andamento");
        tarefasManager.remover(tarefaExtra);
        extrasManager.remover(pesquisa);
        componentes.remove(pesquisa);

        // Confere que um projeto pode existir sem estar associado a um componente.
        Projeto independente = new Projeto("Projeto pessoal", "Sem componente",
                hoje.plusDays(8), hoje, null);
        projetosManager.cadastrar(independente);
        if (independente.getComponente() != null) throw new AssertionError("Projeto independente deveria aceitar componente nulo.");
        projetosManager.remover(independente);

        if (!disciplinas.isEmpty() || !projetos.isEmpty() || !eventos.isEmpty() || !extras.isEmpty()) {
            throw new AssertionError("As listas não foram limpas corretamente.");
        }

        System.out.println("Testes dos gerenciadores aprovados.");
    }
}

package testes;

import modelo.*;
import gerenciamento.*;
import analise.*;
import excecoes.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class TesteRF03RF04 {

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

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 5);

    // Projeto com prazo final daqui a "diasAtePrazo" dias e uma tarefa
    // para cada status informado (prazos sempre <= prazo final).
    private static Projeto criarProjeto(Disciplina disciplina,
                                        String titulo,
                                        int diasAtePrazo,
                                        String... status) throws Exception {

        Projeto projeto = new Projeto(titulo, "", HOJE.plusDays(diasAtePrazo),
                HOJE.minusDays(30), disciplina);

        for (int i = 0; i < status.length; i++) {
            projeto.adicionarTarefa(new Tarefa("T" + (i + 1), "",
                    HOJE.plusDays(diasAtePrazo), "Alta", status[i],
                    projeto, null));
        }
        return projeto;
    }

    public static void main(String[] args) throws Exception {

        System.out.println("================================");
        System.out.println(" TESTES RF03 E RF04 - SPRINTWISE");
        System.out.println("================================");

        DisciplinaManager disciplinaManager = new DisciplinaManager();
        ExtracurricularManager extraManager = new ExtracurricularManager();
        EventoManager eventoManager =
                new EventoManager(disciplinaManager, extraManager);

        Disciplina poo = new Disciplina("POO", "Professor A", "TI0142");
        Disciplina bd = new Disciplina("Banco de Dados", "Professor B", "TI0200");
        disciplinaManager.cadastrarDisciplina(poo);
        disciplinaManager.cadastrarDisciplina(bd);

        // =====================================
        // RF03 - EVENTOS
        // =====================================

        System.out.println("\n--- TESTES DE EVENTOS ---");

        Prova prova = new Prova("Prova 1", "Conteúdo até herança",
                HOJE.plusDays(10), LocalTime.of(14, 0), poo, "Unidades 1 e 2");
        Evento seminario = new Evento("Seminário", "",
                HOJE.plusDays(3), null, poo);
        Evento aulaPratica = new Evento("Aula prática", "Laboratório",
                HOJE.plusDays(3), LocalTime.of(8, 0), bd);
        Evento semData = new Evento("Reunião a definir", "", null, null, bd);
        Evento passado = new Evento("Prova antiga", "",
                HOJE.minusDays(5), null, bd);

        eventoManager.cadastrarEvento(prova);
        eventoManager.cadastrarEvento(seminario);
        eventoManager.cadastrarEvento(aulaPratica);
        eventoManager.cadastrarEvento(semData);
        eventoManager.cadastrarEvento(passado);

        verificar(eventoManager.listarEventos().size() == 5,
                "Cadastrar eventos e listar");

        verificar(eventoManager.buscarEvento("prova 1", poo) == prova,
                "Buscar evento pelo título e disciplina");

        verificar(poo.getAtividades().contains(prova),
                "Evento fica associado à disciplina");

        verificar(prova.getTipo() == TipoEvento.PROVA
                && seminario.getTipo() == TipoEvento.OUTROS,
                "Prova tem tipo PROVA e evento sem tipo cai em Outros");

        Evento apresentacao = new Evento("Apresentação final", "",
                HOJE.plusDays(15), null, poo, TipoEvento.APRESENTACAO);
        Evento praticaLab = new Evento("Lab de SQL", "",
                HOJE.plusDays(16), null, bd, TipoEvento.AULA_PRATICA);
        Evento semin2 = new Evento("Seminário de BD", "",
                HOJE.plusDays(17), null, bd, TipoEvento.SEMINARIO);
        eventoManager.cadastrarEvento(apresentacao);
        eventoManager.cadastrarEvento(praticaLab);
        eventoManager.cadastrarEvento(semin2);

        verificar(apresentacao.getTipo() == TipoEvento.APRESENTACAO
                && praticaLab.getTipo() == TipoEvento.AULA_PRATICA
                && semin2.getTipo() == TipoEvento.SEMINARIO,
                "Cadastrar eventos dos tipos seminário, apresentação e aula prática");

        verificar(eventoManager.listarPorTipo(TipoEvento.APRESENTACAO)
                .equals(List.of(apresentacao))
                && eventoManager.listarPorTipo(TipoEvento.PROVA).size() == 1
                && eventoManager.listarPorTipo(TipoEvento.OUTROS).size() == 4,
                "Listar eventos por tipo");

        esperarExcecao(IllegalArgumentException.class,
                () -> new Evento("Falsa prova", "", HOJE, null, poo,
                        TipoEvento.PROVA),
                "Tipo PROVA só vale para a classe Prova");

        esperarExcecao(IllegalArgumentException.class,
                () -> new Evento("Sem tipo", "", HOJE, null, poo, null),
                "Impedir tipo nulo");

        // Os eventos extras acima são removidos para manter os
        // cenários seguintes iguais aos originais.
        eventoManager.removerEvento("Apresentação final", poo);
        eventoManager.removerEvento("Lab de SQL", bd);
        eventoManager.removerEvento("Seminário de BD", bd);

        verificar(!(((Object) prova) instanceof Tarefa),
                "Evento não é tarefa (RN07)");

        esperarExcecao(IllegalArgumentException.class,
                () -> eventoManager.cadastrarEvento(
                        new Evento("  ", "", HOJE, null, poo)),
                "Impedir evento sem título");

        esperarExcecao(DisciplinaNaoEncontradaException.class,
                () -> eventoManager.cadastrarEvento(new Evento("Prova X", "",
                        HOJE, null,
                        new Disciplina("Não cadastrada", "P", "XX000"))),
                "Impedir evento em disciplina não cadastrada (RN02)");

        esperarExcecao(DisciplinaNaoEncontradaException.class,
                () -> eventoManager.cadastrarEvento(
                        new Evento("Prova Y", "", HOJE, null, null)),
                "Impedir evento sem disciplina");

        esperarExcecao(AtividadeDuplicadaException.class,
                () -> eventoManager.cadastrarEvento(
                        new Evento("Prova 1", "", HOJE, null, poo)),
                "Impedir título duplicado na mesma disciplina");

        esperarExcecao(IllegalArgumentException.class,
                () -> eventoManager.cadastrarEvento(new Evento("Só hora", "",
                        null, LocalTime.of(9, 0), poo)),
                "Impedir hora sem data");

        List<Evento> cronologico = eventoManager.listarEventos();
        verificar(cronologico.get(0) == passado
                && cronologico.get(1) == aulaPratica
                && cronologico.get(2) == seminario
                && cronologico.get(3) == prova
                && cronologico.get(4) == semData,
                "Listar em ordem cronológica (hora vazia depois, sem data por último)");

        verificar(eventoManager.listarPorComponente(poo).size() == 2
                && eventoManager.listarPorComponente(poo).get(0) == seminario,
                "Listar eventos de uma disciplina");

        List<Evento> proximos = eventoManager.listarProximos(HOJE, 2);
        verificar(proximos.size() == 2 && proximos.get(0) == aulaPratica
                && proximos.get(1) == seminario,
                "Próximos compromissos ignoram passados e sem data e respeitam o limite");

        eventoManager.editarEvento("Seminário", poo, "Seminário final",
                "Apresentação em grupo", HOJE.plusDays(4),
                LocalTime.of(10, 30));

        verificar(seminario.getTitulo().equals("Seminário final")
                && seminario.getDescricao().equals("Apresentação em grupo")
                && seminario.getData().equals(HOJE.plusDays(4))
                && seminario.getHora().equals(LocalTime.of(10, 30)),
                "Editar evento");

        esperarExcecao(AtividadeDuplicadaException.class,
                () -> eventoManager.editarEvento("Seminário final", poo,
                        "Prova 1", "", HOJE, null),
                "Impedir edição para título já existente");

        verificar(seminario.getTitulo().equals("Seminário final"),
                "Edição inválida não altera o evento");

        eventoManager.removerEvento("Prova antiga", bd);
        verificar(eventoManager.listarEventos().size() == 4
                && !bd.getAtividades().contains(passado),
                "Remover evento (também sai da disciplina)");

        esperarExcecao(AtividadeNaoEncontradaException.class,
                () -> eventoManager.buscarEvento("Prova antiga", bd),
                "Buscar evento removido falha");

        // =====================================
        // RF04 - PROGRESSO
        // =====================================

        System.out.println("\n--- TESTES DE PROGRESSO ---");

        AnalisadorProgresso progresso = new AnalisadorProgresso();

        Projeto vazio = criarProjeto(poo, "Vazio", 20);
        verificar(progresso.percentualConclusao(vazio) == 0.0,
                "Projeto sem tarefas tem 0%");

        Projeto p25 = criarProjeto(poo, "Quarto", 20,
                "Concluída", "Pendente", "Pendente", "Em andamento");
        verificar(progresso.totalTarefas(p25) == 4
                && progresso.tarefasConcluidas(p25) == 1,
                "Contar total e concluídas");
        verificar(progresso.percentualConclusao(p25) == 25.0,
                "1 de 4 tarefas concluídas = 25%");

        Projeto p100 = criarProjeto(poo, "Completo", 20,
                "Concluída", "concluída");
        verificar(progresso.percentualConclusao(p100) == 100.0,
                "Todas concluídas = 100%");

        p25.listarTarefas().get(1).setStatus("Concluída");
        verificar(progresso.percentualConclusao(p25) == 50.0,
                "Percentual acompanha a mudança de status");

        verificar(progresso.descreverProgresso(vazio)
                .equals("0% (nenhuma tarefa associada a este projeto)"),
                "Projeto sem tarefas mostra aviso junto do 0%");

        verificar(progresso.descreverProgresso(
                criarProjeto(poo, "Texto", 20, "Concluída", "Pendente",
                        "Pendente", "Pendente"))
                .equals("25% (1 de 4 tarefas concluídas)"),
                "Projeto com tarefas mostra percentual e contagem");

        verificar(progresso.projetoConcluido(p100)
                && !progresso.projetoConcluido(p25)
                && !progresso.projetoConcluido(vazio),
                "Projeto concluído = tem tarefas e todas concluídas");

        verificar(progresso.percentualConclusao(p25) == 50.0
                && eventoManager.listarEventos().size() == 4,
                "Eventos existentes não alteram o progresso (RN07)");

        // =====================================
        // RF04 - ATRASOS E RISCO
        // =====================================

        System.out.println("\n--- TESTES DE ATRASO ---");

        AnalisadorRisco risco = new AnalisadorRisco();

        Projeto base = criarProjeto(poo, "Base", 30);
        Tarefa vencida = new Tarefa("Vencida", "", HOJE.minusDays(1),
                "Alta", "Pendente", base, null);
        Tarefa venceHoje = new Tarefa("Vence hoje", "", HOJE,
                "Alta", "Em andamento", base, null);
        Tarefa daqui3 = new Tarefa("Daqui 3 dias", "", HOJE.plusDays(3),
                "Média", "Pendente", base, null);
        Tarefa daqui4 = new Tarefa("Daqui 4 dias", "", HOJE.plusDays(4),
                "Baixa", "Pendente", base, null);
        Tarefa vencidaConcluida = new Tarefa("Feita", "", HOJE.minusDays(2),
                "Alta", "Concluída", base, null);

        verificar(risco.tarefaAtrasada(vencida, HOJE),
                "Tarefa com prazo vencido está atrasada");
        verificar(!risco.tarefaAtrasada(venceHoje, HOJE),
                "Tarefa que vence hoje não está atrasada");
        verificar(!risco.tarefaAtrasada(vencidaConcluida, HOJE),
                "Tarefa concluída nunca está atrasada");
        verificar(risco.tarefaProxima(venceHoje, HOJE)
                && risco.tarefaProxima(daqui3, HOJE),
                "Prazo em até 3 dias é próximo");
        verificar(!risco.tarefaProxima(daqui4, HOJE)
                && !risco.tarefaProxima(vencida, HOJE)
                && !risco.tarefaProxima(vencidaConcluida, HOJE),
                "Prazo distante, atrasada ou concluída não é próxima");

        List<Tarefa> todas = List.of(vencida, venceHoje, daqui3, daqui4,
                vencidaConcluida);
        verificar(risco.tarefasAtrasadas(todas, HOJE).equals(List.of(vencida)),
                "Listar tarefas atrasadas");
        verificar(risco.tarefasProximas(todas, HOJE)
                .equals(List.of(venceHoje, daqui3)),
                "Listar tarefas próximas em ordem de prazo");

        System.out.println("\n--- TESTES DE RISCO (RN06) ---");

        Projeto concluido = criarProjeto(poo, "Concluido", -2,
                "Concluída", "Concluída");
        verificar(risco.classificar(concluido, HOJE).getNivel()
                == NivelRisco.SEM_RISCO,
                "Projeto concluído não tem risco, mesmo com prazo vencido");

        Projeto comAtrasada = criarProjeto(poo, "ComAtrasada", 20,
                "Concluída", "Concluída", "Concluída");
        Tarefa atrasada = new Tarefa("Atrasada", "", HOJE.minusDays(1),
                "Alta", "Pendente", comAtrasada, null);
        comAtrasada.adicionarTarefa(atrasada);
        ResultadoRisco r = risco.classificar(comAtrasada, HOJE);
        verificar(r.getNivel() == NivelRisco.ALTO
                && !r.getMotivos().isEmpty(),
                "Tarefa atrasada => ALTO, com motivo");

        verificar(risco.classificar(criarProjeto(poo, "A1", 3,
                "Pendente", "Pendente", "Concluída"), HOJE).getNivel()
                == NivelRisco.ALTO,
                "Prazo em 3 dias com mais da metade pendente => ALTO");

        verificar(risco.classificar(criarProjeto(poo, "A2", 3,
                "Pendente", "Concluída", "Em andamento", "Concluída"), HOJE)
                .getNivel() == NivelRisco.MEDIO,
                "Prazo em 3 dias com exatamente metade pendente => MÉDIO");

        verificar(risco.classificar(criarProjeto(poo, "M1", 5,
                "Pendente", "Concluída", "Concluída"), HOJE).getNivel()
                == NivelRisco.MEDIO,
                "Prazo em 5 dias com pendência => MÉDIO");

        verificar(risco.classificar(criarProjeto(poo, "M2", 5,
                "Pendente", "Pendente", "Pendente"), HOJE).getNivel()
                == NivelRisco.MEDIO,
                "Prazo em 5 dias com tudo pendente => MÉDIO (limite de 3 dias não atingido)");

        verificar(risco.classificar(criarProjeto(poo, "M3", 7,
                "Pendente"), HOJE).getNivel() == NivelRisco.MEDIO,
                "Prazo em exatamente 7 dias => MÉDIO");

        verificar(risco.classificar(criarProjeto(poo, "B1", 8,
                "Pendente"), HOJE).getNivel() == NivelRisco.BAIXO,
                "Prazo em 8 dias => BAIXO");

        verificar(risco.classificar(criarProjeto(poo, "B2", 2,
                "Concluída", "Concluída"), HOJE).getNivel()
                == NivelRisco.SEM_RISCO,
                "Prazo próximo mas tudo concluído => sem risco");

        verificar(risco.classificar(criarProjeto(poo, "V1", -1,
                "Pendente"), HOJE).getNivel() == NivelRisco.ALTO,
                "Prazo final já vencido com pendência => ALTO");

        System.out.println("\n--- TESTES DE RISCO: PROJETO SEM TAREFAS ---");

        verificar(risco.classificar(criarProjeto(poo, "S1", 1), HOJE)
                .getNivel() == NivelRisco.ALTO,
                "Sem tarefas e prazo amanhã => ALTO");
        verificar(risco.classificar(criarProjeto(poo, "S2", 3), HOJE)
                .getNivel() == NivelRisco.ALTO,
                "Sem tarefas e prazo em 3 dias => ALTO");
        verificar(risco.classificar(criarProjeto(poo, "S3", 4), HOJE)
                .getNivel() == NivelRisco.MEDIO,
                "Sem tarefas e prazo em 4 dias => MÉDIO");
        verificar(risco.classificar(criarProjeto(poo, "S4", 7), HOJE)
                .getNivel() == NivelRisco.MEDIO,
                "Sem tarefas e prazo em 7 dias => MÉDIO");
        verificar(risco.classificar(criarProjeto(poo, "S5", 8), HOJE)
                .getNivel() == NivelRisco.BAIXO,
                "Sem tarefas e prazo em 8 dias => BAIXO");
        verificar(risco.classificar(criarProjeto(poo, "S6", -1), HOJE)
                .getNivel() == NivelRisco.ALTO,
                "Sem tarefas e prazo vencido => ALTO");
        ResultadoRisco semTarefas =
                risco.classificar(criarProjeto(poo, "S7", 2), HOJE);
        verificar(!semTarefas.getMotivos().isEmpty()
                && semTarefas.getMotivos().get(0).contains("sem tarefas"),
                "Projeto sem tarefas informa o motivo da classificação");
        verificar(progresso.percentualConclusao(
                criarProjeto(poo, "S8", 2)) == 0.0,
                "Projeto sem tarefas continua com 0% de progresso");

        Projeto dinamico = new Projeto("Dinamico", "", HOJE.plusDays(20),
                HOJE.minusDays(30), poo);
        dinamico.adicionarTarefa(new Tarefa("D1", "", HOJE.plusDays(2),
                "Alta", "Pendente", dinamico, null));
        dinamico.adicionarTarefa(new Tarefa("D2", "", HOJE.plusDays(2),
                "Alta", "Pendente", dinamico, null));
        verificar(risco.classificar(dinamico, HOJE).getNivel()
                == NivelRisco.BAIXO, "Antes da mudança: BAIXO");
        dinamico.setPrazoFinal(HOJE.plusDays(3));
        verificar(risco.classificar(dinamico, HOJE).getNivel()
                == NivelRisco.ALTO,
                "Risco é recalculado quando o prazo muda");

        Projeto atencao1 = criarProjeto(bd, "Atencao1", 6, "Pendente");
        Projeto atencao2 = criarProjeto(bd, "Atencao2", 2,
                "Pendente", "Pendente");
        Projeto tranquilo = criarProjeto(bd, "Tranquilo", 40, "Pendente");
        List<Projeto> atencao = risco.projetosQueDemandamAtencao(
                List.of(tranquilo, atencao1, atencao2, p100), HOJE);
        verificar(atencao.equals(List.of(atencao2, atencao1)),
                "Projetos que demandam atenção: ALTO antes de MÉDIO, sem baixo/concluído");

        // RN07: a análise de risco é só de projetos/tarefas.
        verificar(risco.classificar(p100, HOJE).getNivel()
                == NivelRisco.SEM_RISCO
                && eventoManager.listarEventos().size() == 4,
                "Eventos não entram na análise de risco");

        System.out.println("\n================================");
        System.out.println(" Aprovados: " + aprovados);
        System.out.println(" Reprovados: " + reprovados);
        System.out.println("================================");

        if (reprovados > 0) {
            System.exit(1);
        }
    }
}

package analise;

import modelo.Projeto;
import modelo.Tarefa;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

// Sem estado: recebe a data de referência ("hoje") em cada chamada,
// o que facilita os testes e evita resultados desatualizados.
// Aplica-se apenas a projetos e tarefas, nunca a eventos (RN07).
// Analisa prazos e tarefas para identificar atrasos, atividades próximas do vencimento e projetos que precisam de atenção.
public class AnalisadorRisco {

    // RN06
    public static final int DIAS_RISCO_ALTO = 3;
    public static final int DIAS_RISCO_MEDIO = 7;

    // RF04: tarefa "próxima do vencimento" (a proposta não fixa o valor).
    public static final int DIAS_TAREFA_PROXIMA = 3;

    private final AnalisadorProgresso progresso = new AnalisadorProgresso();

    // ---------- Tarefas ----------

    // Atrasada: não concluída e com prazo anterior a hoje.
    // Verifica se a tarefa não foi concluída e tem prazo anterior à data de referência.
    public boolean tarefaAtrasada(Tarefa tarefa, LocalDate hoje) {
        validar(tarefa, hoje);
        return !AnalisadorProgresso.tarefaConcluida(tarefa)
            && tarefa.getPrazoEntrega().isBefore(hoje);
    }

    // Próxima do prazo: não concluída, não atrasada e vencendo em até
    // DIAS_TAREFA_PROXIMA dias (o próprio dia de hoje conta).
    // Verifica se a tarefa não concluída vence hoje ou dentro dos próximos dias definidos.
    public boolean tarefaProxima(Tarefa tarefa, LocalDate hoje) {
        validar(tarefa, hoje);

        if (AnalisadorProgresso.tarefaConcluida(tarefa)) {
            return false;
        }

        long dias = ChronoUnit.DAYS.between(hoje, tarefa.getPrazoEntrega());
        return dias >= 0 && dias <= DIAS_TAREFA_PROXIMA;
    }

    // Monta a lista de tarefas atrasadas e ordena pelo prazo mais próximo.

    public List<Tarefa> tarefasAtrasadas(Collection<Tarefa> tarefas,
                                         LocalDate hoje) {
        List<Tarefa> resultado = new ArrayList<>();
        for (Tarefa tarefa : tarefas) {
            if (tarefaAtrasada(tarefa, hoje)) {
                resultado.add(tarefa);
            }
        }
        resultado.sort(Comparator.comparing(Tarefa::getPrazoEntrega));
        return List.copyOf(resultado);
    }

    // Monta a lista de tarefas próximas do vencimento e ordena pelo prazo.

    public List<Tarefa> tarefasProximas(Collection<Tarefa> tarefas,
                                        LocalDate hoje) {
        List<Tarefa> resultado = new ArrayList<>();
        for (Tarefa tarefa : tarefas) {
            if (tarefaProxima(tarefa, hoje)) {
                resultado.add(tarefa);
            }
        }
        resultado.sort(Comparator.comparing(Tarefa::getPrazoEntrega));
        return List.copyOf(resultado);
    }

    // ---------- Projetos ----------

    // RN06. "Pendente" aqui significa não concluída (Pendente ou
    // Em andamento), conforme a RN04.
    // Classifica o risco do projeto usando o prazo final e a quantidade de tarefas pendentes.
    public ResultadoRisco classificar(Projeto projeto, LocalDate hoje) {

        if (projeto == null || hoje == null) {
            throw new IllegalArgumentException(
                "O projeto e a data de referência não podem ser nulos.");
        }

        if (progresso.projetoConcluido(projeto)) {
            return ResultadoRisco.semRisco();
        }

        List<Tarefa> tarefas = projeto.listarTarefas();
        int total = tarefas.size();

        // Projeto sem tarefas: não há andamento a medir, então o risco
        // depende só de quão perto está o prazo final.
        if (total == 0) {
            return classificarSemTarefas(projeto, hoje);
        }
        int pendentes = total - progresso.tarefasConcluidas(projeto);
        long atrasadas = tarefas.stream()
            .filter(t -> tarefaAtrasada(t, hoje)).count();
        long dias = ChronoUnit.DAYS.between(hoje, projeto.getPrazoFinal());

        // Risco alto: qualquer um dos dois critérios basta.
        List<String> motivosAlto = new ArrayList<>();

        if (atrasadas > 0) {
            motivosAlto.add(atrasadas + " tarefa(s) atrasada(s)");
        }

        if (dias <= DIAS_RISCO_ALTO && pendentes * 2 > total) {
            motivosAlto.add(descreverPrazo(dias)
                + " e mais da metade das tarefas pendentes ("
                + pendentes + " de " + total + ")");
        }

        if (!motivosAlto.isEmpty()) {
            return new ResultadoRisco(NivelRisco.ALTO, motivosAlto);
        }

        // Risco médio.
        if (dias <= DIAS_RISCO_MEDIO && pendentes > 0) {
            return new ResultadoRisco(NivelRisco.MEDIO, List.of(
                descreverPrazo(dias) + " e ainda há tarefas pendentes ("
                + pendentes + " de " + total + ")"));
        }

        return new ResultadoRisco(NivelRisco.BAIXO,
            List.of("Nenhum fator de risco identificado."));
    }

    // Mais de 7 dias: baixo; de 4 a 7 dias: médio; até 3 dias (ou já
    // vencido): alto. Usa os mesmos limites da RN06.
    // Classifica o risco de um projeto sem tarefas considerando apenas o prazo final.
    private ResultadoRisco classificarSemTarefas(Projeto projeto,
                                                 LocalDate hoje) {

        long dias = ChronoUnit.DAYS.between(hoje, projeto.getPrazoFinal());
        String motivo = "Projeto sem tarefas cadastradas: "
            + descreverPrazo(dias).toLowerCase();

        if (dias <= DIAS_RISCO_ALTO) {
            return new ResultadoRisco(NivelRisco.ALTO, List.of(motivo));
        }

        if (dias <= DIAS_RISCO_MEDIO) {
            return new ResultadoRisco(NivelRisco.MEDIO, List.of(motivo));
        }

        return new ResultadoRisco(NivelRisco.BAIXO, List.of(motivo));
    }

    // Projetos de risco alto ou médio, do mais crítico para o menos,
    // desempatando pelo prazo final mais próximo.
    // Retorna projetos de risco alto ou médio, priorizando os mais críticos.
    public List<Projeto> projetosQueDemandamAtencao(
            Collection<Projeto> projetos, LocalDate hoje) {

        List<Projeto> resultado = new ArrayList<>();
        for (Projeto projeto : projetos) {
            NivelRisco nivel = classificar(projeto, hoje).getNivel();
            if (nivel == NivelRisco.ALTO || nivel == NivelRisco.MEDIO) {
                resultado.add(projeto);
            }
        }

        resultado.sort(
            Comparator.comparing(
                    (Projeto p) -> classificar(p, hoje).getNivel(),
                    Comparator.reverseOrder())
                .thenComparing(Projeto::getPrazoFinal));

        return List.copyOf(resultado);
    }

    // Transforma a diferença entre hoje e o prazo em uma mensagem de texto.

    private String descreverPrazo(long dias) {
        if (dias < 0) {
            return "Prazo final vencido há " + (-dias) + " dia(s)";
        }
        if (dias == 0) {
            return "Prazo final é hoje";
        }
        return "Prazo final em " + dias + " dia(s)";
    }

    // Verifica se a tarefa e a data de referência foram informadas.

    private void validar(Tarefa tarefa, LocalDate hoje) {
        if (tarefa == null || hoje == null) {
            throw new IllegalArgumentException(
                "A tarefa e a data de referência não podem ser nulas.");
        }
    }
}

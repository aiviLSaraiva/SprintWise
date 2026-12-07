package analise;

import modelo.Projeto;
import modelo.Tarefa;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

public class AnalisadorRisco {

    public static final int DIAS_RISCO_ALTO = 3;
    public static final int DIAS_RISCO_MEDIO = 7;


    public static final int DIAS_TAREFA_PROXIMA = 3;

    //essa classe usa um AnalisadorProgresso por dentro, para reaproveitar o que ele ja sabe
    //(contar tarefas concluidas, ver se o projeto ta concluido)
    private final AnalisadorProgresso progresso = new AnalisadorProgresso();


    // atrasada: nao concluida e com prazo anterior a hoje
    public boolean tarefaAtrasada(Tarefa tarefa, LocalDate hoje) {
        validar(tarefa, hoje);
        return !AnalisadorProgresso.tarefaConcluida(tarefa)
            && tarefa.getPrazoEntrega().isBefore(hoje);
    }

    // proxima do prazo: nao concluida, nao atrasada e vencendo em ate
    // DIAS_TAREFA_PROXIMA dias (o proprio dia de hoje conta)
    public boolean tarefaProxima(Tarefa tarefa, LocalDate hoje) {
        validar(tarefa, hoje);

        if (AnalisadorProgresso.tarefaConcluida(tarefa)) {
            return false;
        }

        long dias = ChronoUnit.DAYS.between(hoje, tarefa.getPrazoEntrega()); /*conta quantos dias faltam,
                                           da positivo se o prazo ta no futuro e negativo se ja passou*/
        return dias >= 0 && dias <= DIAS_TAREFA_PROXIMA; /*esta proxima quando faltam de 0 a 3 dias,
                                           dias >= 0 existe para excluir tarefas atrasadas */
    }

    //percorre uma lista de tarefas, ordena pelo prazo e devolve uma lista
    public List<Tarefa> tarefasAtrasadas(Collection<Tarefa> tarefas,
                                         LocalDate hoje) { //parametro collection eh um tipo mais geral que list
        List<Tarefa> resultado = new ArrayList<>();
        for (Tarefa tarefa : tarefas) {
            if (tarefaAtrasada(tarefa, hoje)) {
                resultado.add(tarefa);
            }
        }
        resultado.sort(Comparator.comparing(Tarefa::getPrazoEntrega));
        return List.copyOf(resultado);
    }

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

        // projeto sem tarefas: nao ha andamento a medir, entao o risco
        // depende so de quao perto esta o prazo final.
        if (total == 0) {
            return classificarSemTarefas(projeto, hoje); //um metodo a parte eh chamado
        }
        int pendentes = total - progresso.tarefasConcluidas(projeto);
        long atrasadas = tarefas.stream().filter(t -> tarefaAtrasada(t, hoje)).count();/*.steam() transforma a lista em fluxo,
        .filter() mantem so as tarefas que passaram no teste e .count() conta quantas sobraram. "t -> tarefaAtrasada(t, hoje)" funciona
            como uma"mini funcao" que diz que para cada t, pergunte se esta atrasada*/
        long dias = ChronoUnit.DAYS.between(hoje, projeto.getPrazoFinal());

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


        if (dias <= DIAS_RISCO_MEDIO && pendentes > 0) {
            return new ResultadoRisco(NivelRisco.MEDIO, List.of(
                descreverPrazo(dias) + " e ainda há tarefas pendentes ("
                + pendentes + " de " + total + ")"));
        }

        return new ResultadoRisco(NivelRisco.BAIXO,
            List.of("Nenhum fator de risco identificado."));
    }

    private ResultadoRisco classificarSemTarefas(Projeto projeto, LocalDate hoje) {

        long dias = ChronoUnit.DAYS.between(hoje, projeto.getPrazoFinal());
        String motivo = "Projeto sem tarefas cadastradas: " + descreverPrazo(dias).toLowerCase(); //deixa a frase em minusculas para encaixar dps dos dois pontos

        if (dias <= DIAS_RISCO_ALTO) {
            return new ResultadoRisco(NivelRisco.ALTO, List.of(motivo));
        }

        if (dias <= DIAS_RISCO_MEDIO) {
            return new ResultadoRisco(NivelRisco.MEDIO, List.of(motivo));
        }

        return new ResultadoRisco(NivelRisco.BAIXO, List.of(motivo));
    }

    // projetos de risco alto ou medio, do mais critico para o menos,
    // desempatando pelo prazo final mais proximo.
    public List<Projeto> projetosQueDemandamAtencao(
            Collection<Projeto> projetos, LocalDate hoje) {

        //filtra os projetos com risco alto ou medio e dps ordena utilizando o enum
        List<Projeto> resultado = new ArrayList<>();
        for (Projeto projeto : projetos) {
            NivelRisco nivel = classificar(projeto, hoje).getNivel();
            if (nivel == NivelRisco.ALTO || nivel == NivelRisco.MEDIO) {
                resultado.add(projeto);
            }
        }
        /*em caso de empate, pelo prazo final mais proximo. "(Projeto p) ->" declara o tipo de parâmetro da "funcao",
         o que prescisa saber para entender a ordenacao*/
        resultado.sort(
            Comparator.comparing((Projeto p) -> classificar(p, hoje).getNivel(),
                            Comparator.reverseOrder())
                .thenComparing(Projeto::getPrazoFinal));

        return List.copyOf(resultado);
    }

    private String descreverPrazo(long dias) {
        if (dias < 0) {
            return "Prazo final vencido há " + (-dias) + " dia(s)";
        }
        if (dias == 0) {
            return "Prazo final é hoje";
        }
        return "Prazo final em " + dias + " dia(s)";
    }

    private void validar(Tarefa tarefa, LocalDate hoje) {
        if (tarefa == null || hoje == null) {
            throw new IllegalArgumentException(
                "A tarefa e a data de referência não podem ser nulas.");
        }
    }
}


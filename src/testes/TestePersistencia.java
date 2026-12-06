package testes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import modelo.Disciplina;
import modelo.Evento;
import modelo.Projeto;
import modelo.Prova;
import modelo.Tarefa;
import persistencia.DadosProjeto;
import persistencia.GerenciadorArquivos;

public class TestePersistencia {

    public static void main(String[] args) throws Exception {
        Disciplina disciplina = new Disciplina(
                "Programação Orientada a Objetos", "Professor", "POO");

        Projeto projeto = new Projeto("SprintWise", "Projeto da disciplina",
                LocalDate.of(2027, 1, 20), LocalDate.now(), disciplina);

        Tarefa tarefa = new Tarefa("Testar salvamento", "Verificar os dados",
                LocalDate.of(2027, 1, 10), "Alta", "Pendente",
                disciplina, projeto);

        projeto.adicionarTarefa(tarefa);
        disciplina.adicionarAtividade(projeto);
        disciplina.adicionarAtividade(tarefa);

        Evento evento = new Evento("Apresentação", "Apresentação do projeto",
                LocalDate.of(2027, 1, 20), LocalTime.of(10, 0), disciplina);
        disciplina.adicionarAtividade(evento);

        Prova prova = new Prova("Prova de POO", "Avaliação",
                LocalDate.of(2027, 1, 15), LocalTime.of(8, 0),
                disciplina, "Herança e polimorfismo");
        disciplina.adicionarAtividade(prova);

        List<Disciplina> disciplinas = new ArrayList<>();
        disciplinas.add(disciplina);
        List<Projeto> projetos = new ArrayList<>();
        projetos.add(projeto);
        List<Evento> eventos = new ArrayList<>();
        eventos.add(evento);
        eventos.add(prova);

        GerenciadorArquivos.salvar(new DadosProjeto(disciplinas, projetos, eventos));
        DadosProjeto dadosCarregados = GerenciadorArquivos.carregar();

        if (dadosCarregados == null
                || dadosCarregados.getDisciplinas().size() != 1
                || dadosCarregados.getProjetos().size() != 1
                || dadosCarregados.getEventos().size() != 2) {
            throw new AssertionError("As listas não foram salvas corretamente.");
        }

        Disciplina disciplinaCarregada = dadosCarregados.getDisciplinas().get(0);
        Projeto projetoCarregado = dadosCarregados.getProjetos().get(0);
        Tarefa tarefaCarregada = projetoCarregado.listarTarefas().get(0);
        Evento eventoCarregado = dadosCarregados.getEventos().get(0);
        Evento provaCarregada = dadosCarregados.getEventos().get(1);

        if (!(provaCarregada instanceof Prova)
                || !((Prova) provaCarregada).getConteudo().equals("Herança e polimorfismo")) {
            throw new AssertionError("Os dados da prova não foram preservados.");
        }

        if (projetoCarregado.getDisciplina() != disciplinaCarregada
                || tarefaCarregada.getProjeto() != projetoCarregado
                || tarefaCarregada.getDisciplina() != disciplinaCarregada
                || eventoCarregado.getDisciplina() != disciplinaCarregada
                || !disciplinaCarregada.getAtividades().contains(projetoCarregado)
                || !disciplinaCarregada.getAtividades().contains(tarefaCarregada)
                || !disciplinaCarregada.getAtividades().contains(eventoCarregado)) {
            throw new AssertionError("As associações não foram preservadas.");
        }

        System.out.println("Teste de persistência aprovado.");
    }
}

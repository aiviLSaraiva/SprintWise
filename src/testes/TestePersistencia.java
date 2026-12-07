package testes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;

import modelo.Disciplina;
import modelo.Componente;
import modelo.Evento;
import modelo.Extracurricular;
import modelo.Projeto;
import modelo.Prova;
import modelo.Tarefa;
import persistencia.DadosProjeto;
import persistencia.GerenciadorArquivos;
import gerenciamento.TarefaManager;

// Testa o salvamento e a recuperação dos dados, incluindo a preservação das associações e o tratamento de erros.
public class TestePersistencia {

// Executa os testes de persistência e lança AssertionError se algum dado não for preservado.
    public static void main(String[] args) throws Exception {
        // Monta dados de exemplo com disciplina, projeto, tarefas e eventos.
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

        // Organiza os objetos nas listas que serão entregues à classe DadosProjeto.
        List<Disciplina> disciplinas = new ArrayList<>();
        disciplinas.add(disciplina);
        List<Projeto> projetos = new ArrayList<>();
        projetos.add(projeto);
        List<Evento> eventos = new ArrayList<>();
        eventos.add(evento);
        eventos.add(prova);
        Extracurricular extracurricular = new Extracurricular("Pesquisa", "Atividade acadêmica");
        Tarefa tarefaExtra = new Tarefa("Ler artigo", "Estudo",
                LocalDate.of(2027, 1, 12), "Baixa", "Pendente", extracurricular, null);
        extracurricular.adicionarAtividade(tarefaExtra);
        List<Extracurricular> extracurriculares = new ArrayList<>();
        extracurriculares.add(extracurricular);

        // Cria uma pasta temporária para não mexer nos arquivos reais do usuário.
        Path pastaTeste = Files.createTempDirectory("sprintwise-teste-");
        java.io.File arquivoTeste = pastaTeste.resolve("sprintwise.dat").toFile();

        // Confere o comportamento esperado quando o arquivo ainda não existe.
        if (GerenciadorArquivos.carregar(arquivoTeste) != null) {
            throw new AssertionError("Um arquivo inexistente deveria retornar null.");
        }

        // Salva os dados de exemplo e depois carrega o arquivo para conferir o resultado.
        GerenciadorArquivos.salvar(
                new DadosProjeto(disciplinas, projetos, eventos, extracurriculares), arquivoTeste);
        DadosProjeto dadosCarregados = GerenciadorArquivos.carregar(arquivoTeste);

        if (dadosCarregados == null
                || dadosCarregados.getDisciplinas().size() != 1
                || dadosCarregados.getProjetos().size() != 1
                || dadosCarregados.getEventos().size() != 2
                || dadosCarregados.getExtracurriculares().size() != 1) {
            throw new AssertionError("As listas não foram salvas corretamente.");
        }

        // Recupera os objetos carregados para verificar se seus dados e vínculos continuam corretos.
        Disciplina disciplinaCarregada = dadosCarregados.getDisciplinas().get(0);
        Projeto projetoCarregado = dadosCarregados.getProjetos().get(0);
        Tarefa tarefaCarregada = projetoCarregado.listarTarefas().get(0);
        Evento eventoCarregado = dadosCarregados.getEventos().get(0);
        Evento provaCarregada = dadosCarregados.getEventos().get(1);
        Extracurricular extraCarregado = dadosCarregados.getExtracurriculares().get(0);

        if (!(provaCarregada instanceof Prova)
                || !((Prova) provaCarregada).getConteudo().equals("Herança e polimorfismo")) {
            throw new AssertionError("Os dados da prova não foram preservados.");
        }

        if (extraCarregado.getAtividades().size() != 1
                || !(extraCarregado.getAtividades().get(0) instanceof Tarefa)
                || ((Tarefa) extraCarregado.getAtividades().get(0)).getComponente() != extraCarregado) {
            throw new AssertionError("A associação extracurricular não foi preservada.");
        }

        // Recria a lista de componentes e verifica se tarefas independentes também foram recuperadas.
        List<Componente> componentesCarregados = new ArrayList<Componente>();
        componentesCarregados.addAll(dadosCarregados.getDisciplinas());
        componentesCarregados.addAll(dadosCarregados.getExtracurriculares());
        TarefaManager tarefasCarregadas = new TarefaManager(
                dadosCarregados.getProjetos(), componentesCarregados);
        if (tarefasCarregadas.listarTodas().size() != 2) {
            throw new AssertionError("As tarefas independentes não foram recuperadas.");
        }

        Tarefa tarefaExtraCarregada = tarefasCarregadas.filtrarPorComponente(extraCarregado).get(0);
        tarefasCarregadas.editar(tarefaExtraCarregada, "Ler artigo atualizado",
                "Leitura revisada", LocalDate.of(2027, 1, 13), "Média", "Em andamento");
        if (!tarefaExtraCarregada.getTitulo().equals("Ler artigo atualizado")
                || !tarefaExtraCarregada.getStatus().equals("Em andamento")) {
            throw new AssertionError("A tarefa extracurricular recuperada não pôde ser editada.");
        }

        tarefasCarregadas.remover(tarefaExtraCarregada);
        if (extraCarregado.getAtividades().contains(tarefaExtraCarregada)
                || tarefasCarregadas.listarTodas().size() != 1) {
            throw new AssertionError("A tarefa extracurricular recuperada não pôde ser removida.");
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

        // Simula um arquivo inválido para testar o tratamento de erro na leitura.
        Path arquivoCorrompido = pastaTeste.resolve("arquivo-corrompido.dat");
        Files.writeString(arquivoCorrompido, "conteudo inválido");

        boolean erroDeLeituraDetectado = false;
        try {
            GerenciadorArquivos.carregar(arquivoCorrompido.toFile());
        } catch (java.io.IOException e) {
            erroDeLeituraDetectado = true;
        }
        if (!erroDeLeituraDetectado) {
            throw new AssertionError("Um arquivo inválido deveria gerar erro de leitura.");
        }

        // Usa um destino inválido para verificar se o erro de gravação é identificado.
        Path destinoInvalido = pastaTeste.resolve("destino-invalido");
        Files.createDirectory(destinoInvalido);

        boolean erroDeGravacaoDetectado = false;
        try {
            GerenciadorArquivos.salvar(
                    new DadosProjeto(disciplinas, projetos, eventos, extracurriculares),
                    destinoInvalido.toFile());
        } catch (java.io.IOException e) {
            erroDeGravacaoDetectado = true;
        }
        if (!erroDeGravacaoDetectado) {
            throw new AssertionError("Salvar em uma pasta deveria gerar erro de gravação.");
        }

        // Apaga os arquivos e a pasta temporária criados durante o teste.
        Files.deleteIfExists(arquivoCorrompido);
        Files.deleteIfExists(destinoInvalido);
        Files.deleteIfExists(arquivoTeste.toPath());
        Files.deleteIfExists(pastaTeste);
        System.out.println("Teste de persistência aprovado.");
    }
}

package gerenciamento;

import excecoes.*;

import modelo.Componente;
import modelo.Evento;
import modelo.TipoEvento;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EventoManager {

    // Ordem cronológica: data, depois hora, depois título.
    // Eventos sem data (ou sem hora no mesmo dia) ficam por último.
    private static final Comparator<Evento> CRONOLOGICA =
        Comparator.comparing(Evento::getData,
                    Comparator.nullsLast(Comparator.naturalOrder()))
                  .thenComparing(Evento::getHora,
                    Comparator.nullsLast(Comparator.naturalOrder()))
                  .thenComparing(e -> e.getTitulo().toLowerCase());

    private List<Evento> eventos;
    private DisciplinaManager disciplinaManager;
    private ExtracurricularManager extracurricularManager;

    public EventoManager(DisciplinaManager disciplinaManager,
                         ExtracurricularManager extracurricularManager) {

        if (disciplinaManager == null || extracurricularManager == null) {
            throw new IllegalArgumentException(
                "Os gerenciadores de disciplinas e extracurriculares " +
                "não podem ser nulos.");
        }

        this.eventos = new ArrayList<>();
        this.disciplinaManager = disciplinaManager;
        this.extracurricularManager = extracurricularManager;
    }

    public void cadastrarEvento(Evento novo)
            throws AtividadeDuplicadaException,
                   DisciplinaNaoEncontradaException {

        if (novo == null) {
            throw new IllegalArgumentException(
                "O evento não pode ser nulo.");
        }

        validarTitulo(novo.getTitulo());
        validarDataHora(novo.getData(), novo.getHora());

        // RN02: o evento precisa estar em uma disciplina cadastrada.
        if (novo.getComponente() == null
                || !componenteCadastrado(novo.getComponente())) {

            throw new DisciplinaNaoEncontradaException(
                "O evento deve estar associado a uma disciplina cadastrada.");
        }

        // Lança AtividadeDuplicadaException se o título já existir
        // na disciplina; só depois o evento entra na lista.
        novo.getComponente().adicionarAtividade(novo);
        this.eventos.add(novo);
    }

    public Evento buscarEvento(String titulo, Componente componente)
            throws AtividadeNaoEncontradaException {

        for (Evento evento : eventos) {
            if (titulo != null
                    && evento.getTitulo().equalsIgnoreCase(titulo)
                    && evento.getComponente() == componente) {

                return evento;
            }
        }

        throw new AtividadeNaoEncontradaException(
            "O evento não foi encontrado.");
    }

    public void editarEvento(String tituloAtual, Componente componente,
                             String novoTitulo, String novaDescricao,
                             LocalDate novaData, LocalTime novaHora)
            throws AtividadeNaoEncontradaException,
                   AtividadeDuplicadaException {

        Evento evento = buscarEvento(tituloAtual, componente);

        validarTitulo(novoTitulo);
        validarDataHora(novaData, novaHora);

        // Valida duplicidade antes de alterar qualquer dado.
        componente.alterarTituloAtividade(evento, novoTitulo);

        evento.setDescricao(novaDescricao);
        evento.setData(novaData);
        evento.setHora(novaHora);
    }

    public void removerEvento(String titulo, Componente componente)
            throws AtividadeNaoEncontradaException {

        Evento evento = buscarEvento(titulo, componente);

        componente.removerAtividade(evento);
        eventos.remove(evento);
    }

    // Todos os eventos em ordem cronológica.
    public List<Evento> listarEventos() {
        List<Evento> resultado = new ArrayList<>(eventos);
        resultado.sort(CRONOLOGICA);
        return List.copyOf(resultado);
    }

    // Eventos de uma disciplina (ou extracurricular), em ordem cronológica.
    public List<Evento> listarPorComponente(Componente componente) {

        if (componente == null) {
            throw new IllegalArgumentException(
                "A disciplina não pode ser nula.");
        }

        List<Evento> resultado = new ArrayList<>();

        for (Evento evento : eventos) {
            if (evento.getComponente() == componente) {
                resultado.add(evento);
            }
        }

        resultado.sort(CRONOLOGICA);
        return List.copyOf(resultado);
    }

    // Eventos de um tipo (prova, seminário etc.), em ordem cronológica.
    public List<Evento> listarPorTipo(TipoEvento tipo) {

        if (tipo == null) {
            throw new IllegalArgumentException(
                "O tipo do evento não pode ser nulo.");
        }

        List<Evento> resultado = new ArrayList<>();

        for (Evento evento : eventos) {
            if (evento.getTipo() == tipo) {
                resultado.add(evento);
            }
        }

        resultado.sort(CRONOLOGICA);
        return List.copyOf(resultado);
    }

    // Próximos compromissos: eventos com data a partir de "hoje",
    // em ordem cronológica, limitados a "limite" itens.
    public List<Evento> listarProximos(LocalDate hoje, int limite) {

        if (hoje == null) {
            throw new IllegalArgumentException(
                "A data de referência não pode ser nula.");
        }

        if (limite <= 0) {
            throw new IllegalArgumentException(
                "O limite deve ser maior que zero.");
        }

        List<Evento> resultado = new ArrayList<>();

        for (Evento evento : listarEventos()) {
            if (evento.getData() != null
                    && !evento.getData().isBefore(hoje)) {

                resultado.add(evento);

                if (resultado.size() == limite) {
                    break;
                }
            }
        }

        return List.copyOf(resultado);
    }

    private boolean componenteCadastrado(Componente componente) {
        return disciplinaManager.listarDisciplinas().contains(componente)
            || extracurricularManager.listarExtracurriculares()
                                     .contains(componente);
    }

    private void validarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException(
                "O título do evento não pode ser vazio.");
        }
    }

    // Data e hora são opcionais, mas uma hora sem data não faz sentido.
    private void validarDataHora(LocalDate data, LocalTime hora) {
        if (data == null && hora != null) {
            throw new IllegalArgumentException(
                "Não é possível informar a hora de um evento sem data.");
        }
    }
}

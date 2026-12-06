package gerenciamento;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import modelo.Componente;
import modelo.Disciplina;
import modelo.Evento;
import modelo.TipoEvento;

public class EventoManager {
    private final List<Evento> eventos;

    public EventoManager(List<Evento> eventos) {
        if (eventos == null) throw new IllegalArgumentException("A lista de eventos não pode ser nula.");
        this.eventos = eventos;
    }

    public void cadastrar(Evento evento) {
        if (evento == null) throw new IllegalArgumentException("O evento não pode ser nulo.");
        validar(evento.getTitulo(), evento.getData(), evento.getHora());
        verificarTitulo(evento, evento.getTitulo(), evento.getComponente());
        eventos.add(evento);
        if (evento.getComponente() != null) evento.getComponente().adicionarAtividade(evento);
    }

    public void editar(Evento evento, String titulo, String descricao, LocalDate data, LocalTime hora) {
        if (!eventos.contains(evento)) throw new IllegalArgumentException("Evento não encontrado.");
        validar(titulo, data, hora);
        verificarTitulo(evento, titulo, evento.getComponente());
        if (evento.getComponente() != null) evento.getComponente().alterarTituloAtividade(evento, titulo);
        else evento.setTitulo(titulo);
        evento.setDescricao(descricao);
        evento.setData(data);
        evento.setHora(hora);
    }

    public void remover(Evento evento) {
        if (!eventos.remove(evento)) throw new IllegalArgumentException("Evento não encontrado.");
        Componente componente = evento.getComponente();
        if (componente != null) componente.removerAtividade(evento);
    }

    public List<Evento> listar() {
        List<Evento> resultado = new ArrayList<>(eventos);
        resultado.sort(Comparator.comparing(Evento::getData,
                Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Evento::getHora, Comparator.nullsLast(Comparator.naturalOrder())));
        return List.copyOf(resultado);
    }

    public List<Evento> listarProximos(LocalDate hoje, int limite) {
        if (hoje == null || limite <= 0) throw new IllegalArgumentException("Data e limite inválidos.");
        List<Evento> resultado = new ArrayList<>();
        for (Evento evento : listar()) {
            if (evento.getData() != null && !evento.getData().isBefore(hoje)) {
                resultado.add(evento);
                if (resultado.size() == limite) break;
            }
        }
        return List.copyOf(resultado);
    }

    public List<Evento> listarPorTipo(TipoEvento tipo) {
        if (tipo == null) throw new IllegalArgumentException("O tipo do evento não pode ser nulo.");
        List<Evento> resultado = new ArrayList<>();
        for (Evento evento : listar()) if (evento.getTipo() == tipo) resultado.add(evento);
        return List.copyOf(resultado);
    }

    public List<Evento> listarPorDisciplina(Disciplina disciplina) {
        if (disciplina == null) throw new IllegalArgumentException("A disciplina não pode ser nula.");
        return listarPorComponente(disciplina);
    }

    public List<Evento> listarPorComponente(Componente componente) {
        if (componente == null) throw new IllegalArgumentException("O componente não pode ser nulo.");
        List<Evento> resultado = new ArrayList<>();
        for (Evento evento : listar()) if (evento.getComponente() == componente) resultado.add(evento);
        return List.copyOf(resultado);
    }

    private void validar(String titulo, LocalDate data, LocalTime hora) {
        if (titulo == null || titulo.isBlank()) throw new IllegalArgumentException("O título do evento não pode ser vazio.");
        if (data == null && hora != null) throw new IllegalArgumentException("Informe uma data antes de definir o horário.");
    }

    private void verificarTitulo(Evento evento, String titulo, Componente componente) {
        for (Evento atual : eventos) {
            if (atual != evento && atual.getComponente() == componente
                    && atual.getTitulo().equalsIgnoreCase(titulo)) {
                throw new IllegalArgumentException("Já existe um evento com esse título neste componente.");
            }
        }
    }
}

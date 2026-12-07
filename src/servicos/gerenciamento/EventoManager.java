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

// Centraliza o gerenciamento de eventos e mantém a associação entre eventos e componentes cadastrados.
public class EventoManager {
    private final List<Evento> eventos;
    private final List<Componente> componentes;

    public EventoManager(List<Evento> eventos, List<Componente> componentes) {
        if (eventos == null || componentes == null) throw new IllegalArgumentException("As listas não podem ser nulas.");
        this.eventos = eventos;
        this.componentes = componentes;
    }

    // Valida o evento, confere o componente e registra a associação antes de adicioná-lo.

    public void cadastrar(Evento evento) {
        if (evento == null) throw new IllegalArgumentException("O evento não pode ser nulo.");
        validar(evento.getTitulo(), evento.getData(), evento.getHora());
        if (evento.getComponente() == null || !componentes.contains(evento.getComponente())) {
            throw new IllegalArgumentException("Selecione uma disciplina ou atividade cadastrada para o evento.");
        }
        verificarTitulo(evento, evento.getTitulo(), evento.getComponente());
        evento.getComponente().adicionarAtividade(evento);
        eventos.add(evento);
    }

    // Atualiza os dados de um evento já cadastrado, mantendo as verificações de título.

    public void editar(Evento evento, String titulo, String descricao, LocalDate data, LocalTime hora) {
        if (!eventos.contains(evento)) throw new IllegalArgumentException("Evento não encontrado.");
        validar(titulo, data, hora);
        verificarTitulo(evento, titulo, evento.getComponente());
        evento.getComponente().alterarTituloAtividade(evento, titulo);
        evento.setDescricao(descricao);
        evento.setData(data);
        evento.setHora(hora);
    }

    // Remove o evento da lista e também do componente ao qual estava associado.

    public void remover(Evento evento) {
        if (!eventos.remove(evento)) throw new IllegalArgumentException("Evento não encontrado.");
        Componente componente = evento.getComponente();
        componente.removerAtividade(evento);
    }

    // Retorna os eventos ordenados por data e horário.

    public List<Evento> listar() {
        List<Evento> resultado = new ArrayList<>(eventos);
        resultado.sort(Comparator.comparing(Evento::getData,
                Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Evento::getHora, Comparator.nullsLast(Comparator.naturalOrder())));
        return List.copyOf(resultado);
    }

    // Lista os próximos eventos a partir de uma data, respeitando a quantidade máxima solicitada.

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

    // Filtra os eventos pelo tipo informado.

    public List<Evento> listarPorTipo(TipoEvento tipo) {
        if (tipo == null) throw new IllegalArgumentException("O tipo do evento não pode ser nulo.");
        List<Evento> resultado = new ArrayList<>();
        for (Evento evento : listar()) if (evento.getTipo() == tipo) resultado.add(evento);
        return List.copyOf(resultado);
    }

    // Filtra os eventos vinculados a uma disciplina.

    public List<Evento> listarPorDisciplina(Disciplina disciplina) {
        if (disciplina == null) throw new IllegalArgumentException("A disciplina não pode ser nula.");
        return listarPorComponente(disciplina);
    }

    // Filtra os eventos vinculados a qualquer componente informado.

    public List<Evento> listarPorComponente(Componente componente) {
        if (componente == null) throw new IllegalArgumentException("O componente não pode ser nulo.");
        List<Evento> resultado = new ArrayList<>();
        for (Evento evento : listar()) if (evento.getComponente() == componente) resultado.add(evento);
        return List.copyOf(resultado);
    }

    // Verifica os campos obrigatórios do evento.

    private void validar(String titulo, LocalDate data, LocalTime hora) {
        if (titulo == null || titulo.isBlank()) throw new IllegalArgumentException("O título do evento não pode ser vazio.");
        if (data == null) throw new IllegalArgumentException("A data do evento é obrigatória.");
    }

    // Impede que dois eventos do mesmo componente tenham o mesmo título.

    private void verificarTitulo(Evento evento, String titulo, Componente componente) {
        for (Evento atual : eventos) {
            if (atual != evento && atual.getComponente() == componente
                    && atual.getTitulo().equalsIgnoreCase(titulo)) {
                throw new IllegalArgumentException("Já existe um evento com esse título neste componente.");
            }
        }
    }
}

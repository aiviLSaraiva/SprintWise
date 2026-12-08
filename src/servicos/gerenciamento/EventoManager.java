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

    //o gerenciador guarda referencias a duas listas, não cria essas listas mas recebe de fora
    private final List<Evento> eventos;
    private final List<Componente> componentes;

    public EventoManager(List<Evento> eventos, List<Componente> componentes) {
        if (eventos == null || componentes == null) throw new IllegalArgumentException("As listas não podem ser nulas.");
        this.eventos = eventos;
        this.componentes = componentes;
    }

    public void cadastrar(Evento evento) {
        if (evento == null) throw new IllegalArgumentException("O evento não pode ser nulo.");
        validar(evento.getTitulo(), evento.getData(), evento.getHora());
        if (evento.getComponente() == null || !componentes.contains(evento.getComponente())) {
            throw new IllegalArgumentException("Selecione uma disciplina ou atividade cadastrada para o evento.");
        }
        verificarTitulo(evento, evento.getTitulo(), evento.getComponente());
        evento.getComponente().adicionarAtividade(evento); // evento cadastrado na espectiva disciplina
        eventos.add(evento); //evento cadastrado na lista geral do gerenciador, para consulta cronologica
    }

    public void editar(Evento evento, String titulo, String descricao, LocalDate data, LocalTime hora) {
        if (!eventos.contains(evento)) throw new IllegalArgumentException("Evento não encontrado.");
        validar(titulo, data, hora);
        verificarTitulo(evento, titulo, evento.getComponente());
        evento.getComponente().alterarTituloAtividade(evento, titulo);
        evento.setDescricao(descricao);
        evento.setData(data);
        evento.setHora(hora);
    }

    public void remover(Evento evento) {
        if (!eventos.remove(evento)) throw new IllegalArgumentException("Evento não encontrado.");
        Componente componente = evento.getComponente();
        componente.removerAtividade(evento);
    }

    public List<Evento> listar() {
        List<Evento> resultado = new ArrayList<>(eventos); // faz uma copia da lista para ordenar sem baguncar a original
        resultado.sort(Comparator.comparing(Evento::getData,
                Comparator.nullsLast(Comparator.naturalOrder()))//ordena pela data
                .thenComparing(Evento::getHora, Comparator.nullsLast(Comparator.naturalOrder())));/*ordena pela hora quando a data eh igual
                                                                                         num mesmo dia, eventos sem hora ficam por ultimo*/
        return List.copyOf(resultado);//devole a lista que nao pode ser alterada
    }

    //percore os eventos ja ordenados e os que tem data de hj, percorre em diante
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

    //percorre a lista ordenada e guarda apenas o do mesmo tipo
    public List<Evento> listarPorTipo(TipoEvento tipo) {
        if (tipo == null) throw new IllegalArgumentException("O tipo do evento não pode ser nulo.");
        List<Evento> resultado = new ArrayList<>();
        for (Evento evento : listar()) if (evento.getTipo() == tipo) resultado.add(evento);
        return List.copyOf(resultado);
    }

    //delea para listarPorComponente pois discilina eh um tipo de componente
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
        if (data == null) throw new IllegalArgumentException("A data do evento é obrigatória.");
    }

    private void verificarTitulo(Evento evento, String titulo, Componente componente) {
        for (Evento atual : eventos) {
            if (atual != evento && atual.getComponente() == componente //ao editar, o evento ja esta na lista. o "==" confere se eh a mesma disciplina
                    && atual.getTitulo().equalsIgnoreCase(titulo)) { //ignora letras mausculas(prova 1 == Prova 1)
                throw new IllegalArgumentException("Já existe um evento com esse título neste componente.");
            }
        }
    }
}

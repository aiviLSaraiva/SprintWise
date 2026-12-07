package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

// Representa um evento acadêmico com data, horário e tipo, podendo estar associado a um componente.
public class Evento extends Atividade {
    private static final long serialVersionUID = 1L;
    private LocalDate data;
    private LocalTime hora;
    private TipoEvento tipo;

    public Evento(String titulo, String descricao, LocalDate data, LocalTime hora, Componente componente) {
        this(titulo, descricao, data, hora, componente, TipoEvento.OUTROS);
    }

    public Evento(String titulo, String descricao, LocalDate data, LocalTime hora,
                  Componente componente, TipoEvento tipo) {
        super(titulo, descricao, componente);
        validarDataHora(data, hora);
        if (tipo == null) throw new IllegalArgumentException("O tipo do evento não pode ser nulo.");
        if (tipo == TipoEvento.PROVA && !(this instanceof Prova)) {
            throw new IllegalArgumentException("Para cadastrar uma prova, use a classe Prova.");
        }
        this.data = data;
        this.hora = hora;
        this.tipo = tipo;
    }

    // Retorna a data do evento.

    public LocalDate getData() { return data; }
    // Retorna o horário do evento.
    public LocalTime getHora() { return hora; }
    // Retorna a disciplina associada, quando o componente for uma disciplina.
    public Disciplina getDisciplina() {
        return getComponente() instanceof Disciplina ? (Disciplina) getComponente() : null;
    }

    // Retorna o tipo do evento, considerando Prova como alternativa para objetos da classe Prova.

    public TipoEvento getTipo() {
        if (tipo == null) return this instanceof Prova ? TipoEvento.PROVA : TipoEvento.OUTROS;
        return tipo;
    }

    // Altera a data após validar o valor informado.

    public void setData(LocalDate data) {
        validarDataHora(data, hora);
        this.data = data;
    }

    // Altera o horário após validar os dados de data e hora.

    public void setHora(LocalTime hora) {
        validarDataHora(data, hora);
        this.hora = hora;
    }

    // Verifica se a data obrigatória foi informada.

    private void validarDataHora(LocalDate data, LocalTime hora) {
        if (data == null) throw new IllegalArgumentException("A data do evento é obrigatória.");
    }

    @Override
    // Retorna o título para facilitar a exibição do evento.
    public String toString() { return getTitulo(); }
}

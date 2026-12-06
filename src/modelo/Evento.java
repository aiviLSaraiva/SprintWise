package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

public class Evento extends Atividade {
    private static final long serialVersionUID = 1L;
    private LocalDate data;
    private LocalTime hora;
    private Disciplina disciplina;
    private TipoEvento tipo;

    public Evento(String titulo, String descricao, LocalDate data, LocalTime hora, Disciplina disciplina) {
        this(titulo, descricao, data, hora, disciplina, TipoEvento.OUTROS);
    }

    public Evento(String titulo, String descricao, LocalDate data, LocalTime hora,
                  Disciplina disciplina, TipoEvento tipo) {
        super(titulo, descricao);
        validarDataHora(data, hora);
        if (tipo == null) throw new IllegalArgumentException("O tipo do evento não pode ser nulo.");
        if (tipo == TipoEvento.PROVA && !(this instanceof Prova)) {
            throw new IllegalArgumentException("Para cadastrar uma prova, use a classe Prova.");
        }
        this.data = data;
        this.hora = hora;
        this.disciplina = disciplina;
        this.tipo = tipo;
    }

    public LocalDate getData() { return data; }
    public LocalTime getHora() { return hora; }
    public Disciplina getDisciplina() { return disciplina; }

    public TipoEvento getTipo() {
        if (tipo == null) return this instanceof Prova ? TipoEvento.PROVA : TipoEvento.OUTROS;
        return tipo;
    }

    public void setData(LocalDate data) {
        validarDataHora(data, hora);
        this.data = data;
    }

    public void setHora(LocalTime hora) {
        validarDataHora(data, hora);
        this.hora = hora;
    }

    private void validarDataHora(LocalDate data, LocalTime hora) {
        if (data == null && hora != null) {
            throw new IllegalArgumentException("Informe uma data antes de definir o horário.");
        }
    }

    @Override
    public String toString() { return getTitulo(); }
}

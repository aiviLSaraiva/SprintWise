package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

public class Evento extends Atividade {

    private LocalDate data;
    private LocalTime hora;
    private final TipoEvento tipo;

    // Evento sem tipo específico: entra na categoria "Outros".
    public Evento(String titulo, String descricao, LocalDate data,
                  LocalTime hora, Componente componente) {
        this(titulo, descricao, data, hora, componente, TipoEvento.OUTROS);
    }

    public Evento(String titulo, String descricao, LocalDate data,
                  LocalTime hora, Componente componente, TipoEvento tipo) {
        super(titulo, descricao, componente);

        if (tipo == null) {
            throw new IllegalArgumentException(
                "O tipo do evento não pode ser nulo.");
        }

        // O tipo PROVA é exclusivo da classe Prova (que guarda o conteúdo).
        if (tipo == TipoEvento.PROVA && !(this instanceof Prova)) {
            throw new IllegalArgumentException(
                "Para cadastrar uma prova, use a classe Prova.");
        }

        this.data = data;
        this.hora = hora;
        this.tipo = tipo;
    }

    public LocalDate getData() {
        return data;
    }

    public LocalTime getHora() {
        return hora;
    }

    public TipoEvento getTipo() {
        return tipo;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }
}

package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

public class Evento extends Atividade {
    private static final long serialVersionUID = 1L;
    private LocalDate data;
    private LocalTime hora;
    private Disciplina disciplina;

    public Evento(String titulo, String descricao, LocalDate data, LocalTime hora, Disciplina disciplina) {
        super(titulo, descricao);
        validarDataHora(data, hora);
        this.data = data;
        this.hora = hora;
        this.disciplina = disciplina;
    }

    public LocalDate getData() { return data; }
    public LocalTime getHora() { return hora; }
    public Disciplina getDisciplina() { return disciplina; }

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

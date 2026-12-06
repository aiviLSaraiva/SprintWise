package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

public class Prova extends Evento {
    private static final long serialVersionUID = 1L;
    private String conteudo;

    public Prova(String titulo, String descricao, LocalDate data, LocalTime hora, Disciplina disciplina, String conteudo) {
        super(titulo, descricao, data, hora, disciplina);
        this.conteudo = conteudo;
    }

    public String getConteudo() {
        return conteudo;
    }

    public void setConteudo(String conteudo) {
        this.conteudo = conteudo;
    }
}

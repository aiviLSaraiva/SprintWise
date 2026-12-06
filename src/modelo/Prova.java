package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

public class Prova extends Evento {
    private static final long serialVersionUID = 1L;
    private String conteudo;

    public Prova(String titulo, String descricao, LocalDate data, LocalTime hora,
                 Disciplina disciplina, String conteudo) {
        super(titulo, descricao, data, hora, disciplina, TipoEvento.PROVA);
        setConteudo(conteudo);
    }

    public String getConteudo() { return conteudo; }

    public void setConteudo(String conteudo) {
        if (conteudo == null || conteudo.isBlank()) {
            throw new IllegalArgumentException("Informe o conteúdo da prova.");
        }
        this.conteudo = conteudo;
    }
}

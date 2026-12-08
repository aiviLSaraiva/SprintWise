package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

public class Prova extends Evento {
    private static final long serialVersionUID = 1L;
    private String conteudo;

    public Prova(String titulo, String descricao, LocalDate data, LocalTime hora,
                 Componente componente, String conteudo) {

        //chama o construtor de Evento e passa o TipoEvento.PROVA fixo
        super(titulo, descricao, data, hora, componente, TipoEvento.PROVA);
        setConteudo(conteudo); //grava o conteudo com o set
    }

    public String getConteudo() { return conteudo; }

    //recusa o conteudo vazio, tanto null quanto so espacos em branco
    public void setConteudo(String conteudo) {
        if (conteudo == null || conteudo.isBlank()) throw new IllegalArgumentException("Informe o conteúdo da prova.");
        this.conteudo = conteudo;
    }
}


package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

// Representa uma prova. É um tipo específico de Evento e acrescenta o conteúdo que será cobrado.
public class Prova extends Evento {
    private static final long serialVersionUID = 1L;
    private String conteudo;

    public Prova(String titulo, String descricao, LocalDate data, LocalTime hora,
                 Componente componente, String conteudo) {
        super(titulo, descricao, data, hora, componente, TipoEvento.PROVA);
        setConteudo(conteudo);
    }

    // Retorna o conteúdo da prova.

    public String getConteudo() { return conteudo; }

    // Atualiza o conteúdo, exigindo que ele seja informado.

    public void setConteudo(String conteudo) {
        if (conteudo == null || conteudo.isBlank()) throw new IllegalArgumentException("Informe o conteúdo da prova.");
        this.conteudo = conteudo;
    }
}

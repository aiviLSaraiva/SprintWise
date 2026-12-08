package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

//herda de atividade, tem titulo, descricao e componente
public class Evento extends Atividade {

    /*programa salva os dados em arquivos transformando objetos em bytes
     o numero eh a versao do arquivo, java confere se a classe ainda eh compativel*/
    private static final long serialVersionUID = 1L;
    private LocalDate data;
    private LocalTime hora;
    private TipoEvento tipo;

    public Evento(String titulo, String descricao, LocalDate data, LocalTime hora, Componente componente) {
        this(titulo, descricao, data, hora, componente, TipoEvento.OUTROS); /* quando alguém cria um eento sem informar o tipo
                                                                            ele é classificado como OUTROS*/
    }

    public Evento(String titulo, String descricao, LocalDate data, LocalTime hora,
                  Componente componente, TipoEvento tipo) {
        super(titulo, descricao, componente);//chama o construtor da classe atividade, que guarda titulo, descricao e componente
        validarDataHora(data, hora);
        if (tipo == null) throw new IllegalArgumentException("O tipo do evento não pode ser nulo.");

        if (tipo == TipoEvento.PROVA && !(this instanceof Prova)) { /*instanceof verifica se um objeto é uma instancia
                                                                     de determinada classe ou de uma classe que herda ela*/
            throw new IllegalArgumentException("Para cadastrar uma prova, use a classe Prova.");
        }
        this.data = data;
        this.hora = hora;
        this.tipo = tipo;
    }

    public LocalDate getData() { return data; }
    public LocalTime getHora() { return hora; }

    /*componente pode ser disciplina ou atividade extracurricular,
     devole disciplina quando o componente eh uma e null quando nao eh*/
    public Disciplina getDisciplina() {
        return getComponente() instanceof Disciplina ? (Disciplina) getComponente() : null;
    }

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

    //hora opcional
    private void validarDataHora(LocalDate data, LocalTime hora) {
        if (data == null) throw new IllegalArgumentException("A data do evento é obrigatória.");
    }

    //faz o evento aparecer pelo título quando a tela coloca numa lista ou caixa de selecao
    @Override /* redefine um método herdado, no caso o toString(), confere se o método escrito
              realmente corresponde a um método herdado*/
    public String toString() { return getTitulo(); }
}
loca numa lista ou caixa de selecao
    @Override
    public String toString() { return getTitulo(); }
}

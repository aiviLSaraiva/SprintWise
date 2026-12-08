package modelo;

//TipoEvento eh enum, ou seja, so pode ter um conjunto fixo e cohecido de valores
public enum TipoEvento {

    //sao declaradas as "constantes" do enum, cada uma eh um objeto do tipo TipoEvento
    PROVA("Prova"),
    SEMINARIO("Seminário"),
    APRESENTACAO("Apresentação"),
    AULA_PRATICA("Aula prática"),
    OUTROS("Outros");

    //private(só o próprio enum mexe nele), final(depois de definido não muda)
    private final String rotulo;

    //construtor que "guarda" os rotulos
    TipoEvento(String rotulo) {
        this.rotulo = rotulo;
    }

    //GET- deixa outras classes lerem o rótulo, mesmo ele sendo private
    public String getRotulo() { return rotulo; }

    /*por padrão o enum vira o nome da constante, o override avisa que vc
   ta substituindo esse comportamento padrao, para devolver o rotulo */
    @Override
    public String toString() { return rotulo; }
}


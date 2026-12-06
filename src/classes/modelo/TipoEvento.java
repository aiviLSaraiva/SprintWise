package modelo;

public enum TipoEvento {

    PROVA("Prova"),
    SEMINARIO("Seminário"),
    APRESENTACAO("Apresentação"),
    AULA_PRATICA("Aula prática"),
    OUTROS("Outros");

    private final String rotulo;

    TipoEvento(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}

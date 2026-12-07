package modelo;

// Enumeração que reúne os tipos de evento disponíveis no sistema e seus rótulos de exibição.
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

    // Retorna o rótulo de exibição do tipo.

    public String getRotulo() { return rotulo; }

    @Override
    // Usa o rótulo como representação textual.
    public String toString() { return rotulo; }
}

package analise;

// Enumeração dos níveis usados na análise de risco de um projeto.
public enum NivelRisco {

    SEM_RISCO("Sem risco (projeto concluído)"),
    BAIXO("Baixo"),
    MEDIO("Médio"),
    ALTO("Alto");

    private final String rotulo;

    NivelRisco(String rotulo) {
        this.rotulo = rotulo;
    }

    // Retorna o texto correspondente ao nível de risco.

    public String getRotulo() {
        return rotulo;
    }

    @Override
    // Retorna o rótulo em vez do nome interno da constante.
    public String toString() {
        return rotulo;
    }
}

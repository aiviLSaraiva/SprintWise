package analise;

public enum NivelRisco {

    SEM_RISCO("Sem risco (projeto concluído)"),
    BAIXO("Baixo"),
    MEDIO("Médio"),
    ALTO("Alto");

    private final String rotulo;

    NivelRisco(String rotulo) {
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

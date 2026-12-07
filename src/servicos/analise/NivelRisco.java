package analise;

public enum NivelRisco { //defineos valores possiveis da classificacao de risco

    SEM_RISCO("Sem risco (projeto concluído)"),
    BAIXO("Baixo"),
    MEDIO("Médio"),
    ALTO("Alto");

    /*os valores enum tem uma ordem natural, que e a ordem que foram escritos
     SEM_RISCO < BAIXO < MEDIO < ALTO*/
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


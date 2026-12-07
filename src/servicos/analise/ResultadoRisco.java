package analise;

import java.util.List;

public class ResultadoRisco {

    private final NivelRisco nivel;
    private final List<String> motivos;

    public ResultadoRisco(NivelRisco nivel, List<String> motivos) {
        this.nivel = nivel;
        this.motivos = List.copyOf(motivos);
    }


    public static ResultadoRisco semRisco() {
        return new ResultadoRisco(NivelRisco.SEM_RISCO,
            List.of("Todas as tarefas do projeto estão concluídas."));
    }


    public NivelRisco getNivel() {
        return nivel;
    }


    public List<String> getMotivos() {
        return motivos;
    }

    @Override
    public String toString() {
        return nivel + " - " + String.join("; ", motivos);
    }
}

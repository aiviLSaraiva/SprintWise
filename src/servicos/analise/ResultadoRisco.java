package analise;

import java.util.List;

// Guarda o resultado da análise de risco: o nível identificado e os motivos que justificam a classificação.
public class ResultadoRisco {

    private final NivelRisco nivel;
    private final List<String> motivos;

    public ResultadoRisco(NivelRisco nivel, List<String> motivos) {
        this.nivel = nivel;
        this.motivos = List.copyOf(motivos);
    }

    // Cria o resultado usado quando todas as tarefas do projeto foram concluídas.

    public static ResultadoRisco semRisco() {
        return new ResultadoRisco(NivelRisco.SEM_RISCO,
            List.of("Todas as tarefas do projeto estão concluídas."));
    }

    // Retorna o nível de risco encontrado.

    public NivelRisco getNivel() {
        return nivel;
    }

    // Retorna os motivos da classificação.

    public List<String> getMotivos() {
        return motivos;
    }

    @Override
    // Monta uma representação textual com o nível e os motivos.
    public String toString() {
        return nivel + " - " + String.join("; ", motivos);
    }
}

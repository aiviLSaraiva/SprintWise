package analise;

import java.util.List;

public class ResultadoRisco {

    private final NivelRisco nivel;
    private final List<String> motivos; //lista de motivos, explica o porque do risco em questao

    public ResultadoRisco(NivelRisco nivel, List<String> motivos) {
        this.nivel = nivel;
        this.motivos = List.copyOf(motivos);
    }

    //metodo que cria um objeto ja pronto para um caso comum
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

    //define como o resultado vira textos
    //ao somar nivel a um texto, o toString do NivelRisco eh chamado, devolvendo o rotulo
    @Override
    public String toString() {
        return nivel + " - " + String.join("; ", motivos);
    }
    //junta todos os motivos separados por ;
}


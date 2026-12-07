package persistencia;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

// Centraliza a leitura e a gravação dos dados do SprintWise.
public class GerenciadorArquivos {

    // Caminho padrão usado para guardar os dados do programa.
    private static final String PASTA_DADOS = "data";
    private static final String ARQUIVO_DADOS = "data/sprintwise.dat";

    // Salva usando o local padrão definido nesta classe.
    public static void salvar(DadosProjeto dados) throws IOException {
        salvar(dados, new File(ARQUIVO_DADOS));
    }

    // Versão que recebe o arquivo como parâmetro, o que também facilita os testes.
    public static void salvar(DadosProjeto dados, File arquivoDados) throws IOException {
        File pasta = arquivoDados.getParentFile();

        // Se a pasta ainda não existir, tenta criá-la antes de gravar.
        if (pasta != null && !pasta.exists() && !pasta.mkdirs()) {
            throw new IOException("Não foi possível criar a pasta de dados.");
        }

        // O try com recursos fecha os fluxos automaticamente ao terminar.
        try (FileOutputStream saida = new FileOutputStream(arquivoDados);
             ObjectOutputStream arquivo = new ObjectOutputStream(saida)) {

            // Converte o objeto em dados e grava no arquivo.
            arquivo.writeObject(dados);
        }
    }

    // Recupera os dados a partir do caminho padrão.
    public static DadosProjeto carregar() throws IOException, ClassNotFoundException {
        return carregar(new File(ARQUIVO_DADOS));
    }

    // Versão que permite informar qual arquivo será lido.
    public static DadosProjeto carregar(File arquivoDados) throws IOException, ClassNotFoundException {

        // Se ainda não existe arquivo salvo, não há dados anteriores para carregar.
        if (!arquivoDados.exists()) {
            return null;
        }

        // Lê o objeto que foi gravado anteriormente e devolve como DadosProjeto.
        try (FileInputStream entrada = new FileInputStream(arquivoDados);
             ObjectInputStream arquivo = new ObjectInputStream(entrada)) {
            return (DadosProjeto) arquivo.readObject();
        }
    }
}

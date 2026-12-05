package persistencia;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class GerenciadorArquivos {
    private static final String PASTA_DADOS = "data";
    private static final String ARQUIVO_DADOS = "data/sprintwise.dat";

    public static void salvar(DadosProjeto dados) throws IOException {
        File pasta = new File(PASTA_DADOS);
        if (!pasta.exists() && !pasta.mkdirs()) {
            throw new IOException("Não foi possível criar a pasta de dados.");
        }

        try (ObjectOutputStream arquivo = new ObjectOutputStream(
                new FileOutputStream(ARQUIVO_DADOS))) {
            arquivo.writeObject(dados);
        }
    }

    public static DadosProjeto carregar() throws IOException, ClassNotFoundException {
        File arquivoDados = new File(ARQUIVO_DADOS);
        if (!arquivoDados.exists()) {
            return null;
        }

        try (ObjectInputStream arquivo = new ObjectInputStream(
                new FileInputStream(arquivoDados))) {
            return (DadosProjeto) arquivo.readObject();
        }
    }
}

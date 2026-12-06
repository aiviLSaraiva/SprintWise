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
        salvar(dados, new File(ARQUIVO_DADOS));
    }

    public static void salvar(DadosProjeto dados, File arquivoDados) throws IOException {
        File pasta = arquivoDados.getParentFile();
        if (pasta != null && !pasta.exists() && !pasta.mkdirs()) {
            throw new IOException("Não foi possível criar a pasta de dados.");
        }

        try (ObjectOutputStream arquivo = new ObjectOutputStream(
                new FileOutputStream(arquivoDados))) {
            arquivo.writeObject(dados);
        }
    }

    public static DadosProjeto carregar() throws IOException, ClassNotFoundException {
        return carregar(new File(ARQUIVO_DADOS));
    }

    public static DadosProjeto carregar(File arquivoDados) throws IOException, ClassNotFoundException {
        if (!arquivoDados.exists()) {
            return null;
        }

        try (ObjectInputStream arquivo = new ObjectInputStream(
                new FileInputStream(arquivoDados))) {
            return (DadosProjeto) arquivo.readObject();
        }
    }
}

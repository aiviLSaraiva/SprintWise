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

        try (FileOutputStream saida = new FileOutputStream(arquivoDados);
             ObjectOutputStream arquivo = new ObjectOutputStream(saida)) {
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

        try (FileInputStream entrada = new FileInputStream(arquivoDados);
             ObjectInputStream arquivo = new ObjectInputStream(entrada)) {
            return (DadosProjeto) arquivo.readObject();
        }
    }
}

package persistencia;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class GerenciadorArquivos {
    private static final String ARQUIVO_DADOS = "data/sprintwise.dat";

    public static void salvar(DadosProjeto dados) throws IOException {
        File pasta = new File("data");
        if (!pasta.exists() && !pasta.mkdirs()) {
            throw new IOException("Não foi possível criar a pasta de dados.");
        }

        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(ARQUIVO_DADOS))) {
            out.writeObject(dados);
        }
    }

    public static DadosProjeto carregar() throws IOException, ClassNotFoundException {
        File arquivo = new File(ARQUIVO_DADOS);
        if (!arquivo.exists()) {
            return null;
        }

        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream(arquivo))) {
            return (DadosProjeto) in.readObject();
        }
    }
}

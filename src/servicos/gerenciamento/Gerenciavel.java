package gerenciamento;

import java.util.List;

    public interface Gerenciador<T> {

        void cadastrar(T item);

        void remover(T item);

        List<T> listar();
    }

}

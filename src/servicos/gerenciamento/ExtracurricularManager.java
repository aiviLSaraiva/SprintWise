package gerenciamento;

import java.util.List;
import modelo.Extracurricular;

public class ExtracurricularManager
        implements Gerenciador<Extracurricular> {

    private final List<Extracurricular> atividades;

    public ExtracurricularManager(
        List<Extracurricular> atividades
    ) {
        if (atividades == null) {
            throw new IllegalArgumentException(
                "A lista não pode ser nula."
            );
        }

        this.atividades = atividades;
    }

    @Override
    public void cadastrar(Extracurricular atividade) {
        if (atividade == null) {
            throw new IllegalArgumentException(
                "A atividade não pode ser nula."
            );
        }

        validarNome(atividade.getNome());

        if (buscarSemErro(atividade.getNome()) != null) {
            throw new IllegalArgumentException(
                "Já existe uma atividade com esse nome."
            );
        }

        atividades.add(atividade);
    }

    public Extracurricular buscar(String nome) {
        Extracurricular encontrada = buscarSemErro(nome);

        if (encontrada == null) {
            throw new IllegalArgumentException(
                "Atividade extracurricular não encontrada."
            );
        }

        return encontrada;
    }

    public void editar(
        Extracurricular atividade,
        String nome,
        String descricao
    ) {
        if (!atividades.contains(atividade)) {
            throw new IllegalArgumentException(
                "Atividade extracurricular não encontrada."
            );
        }

        validarNome(nome);

        Extracurricular outra = buscarSemErro(nome);

        if (outra != null && outra != atividade) {
            throw new IllegalArgumentException(
                "Já existe uma atividade com esse nome."
            );
        }

        atividade.setNome(nome);
        atividade.setDescricao(descricao);
    }

    @Override
    public void remover(Extracurricular atividade) {
        if (!atividades.contains(atividade)) {
            throw new IllegalArgumentException(
                "Atividade extracurricular não encontrada."
            );
        }

        if (!atividade.getAtividades().isEmpty()) {
            throw new IllegalArgumentException(
                "Remova as atividades vinculadas antes de excluir."
            );
        }

        atividades.remove(atividade);
    }

    @Override
    public List<Extracurricular> listar() {
        return List.copyOf(atividades);
    }

    private Extracurricular buscarSemErro(String nome) {
        if (nome == null) {
            return null;
        }

        for (Extracurricular atual : atividades) {
            if (atual.getNome().equalsIgnoreCase(nome)) {
                return atual;
            }
        }

        return null;
    }

    private void validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                "O nome não pode ser vazio."
            );
        }
    }
}

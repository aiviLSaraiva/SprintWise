package gerenciamento;

import java.util.List;
import modelo.Disciplina;

public class DisciplinaManager implements Gerenciador<Disciplina> {

    private final List<Disciplina> disciplinas;

    public DisciplinaManager(List<Disciplina> disciplinas) {
        if (disciplinas == null) {
            throw new IllegalArgumentException(
                "A lista de disciplinas não pode ser nula."
            );
        }
        this.disciplinas = disciplinas;
    }

    @Override
    public void cadastrar(Disciplina disciplina) {
        if (disciplina == null) {
            throw new IllegalArgumentException(
                "A disciplina não pode ser nula."
            );
        }

        validar(
            disciplina.getNome(),
            disciplina.getProfessor(),
            disciplina.getCodigo()
        );

        for (Disciplina atual : disciplinas) {
            if (atual.getCodigo().equalsIgnoreCase(disciplina.getCodigo())) {
                throw new IllegalArgumentException(
                    "Já existe uma disciplina com esse código."
                );
            }
        }

        disciplinas.add(disciplina);
    }

    public void editar(
        Disciplina disciplina,
        String nome,
        String professor,
        String codigo
    ) {
        if (!disciplinas.contains(disciplina)) {
            throw new IllegalArgumentException(
                "Disciplina não encontrada."
            );
        }

        validar(nome, professor, codigo);

        for (Disciplina atual : disciplinas) {
            if (atual != disciplina
                    && atual.getCodigo().equalsIgnoreCase(codigo)) {
                throw new IllegalArgumentException(
                    "Já existe uma disciplina com esse código."
                );
            }
        }

        disciplina.setNome(nome);
        disciplina.setProfessor(professor);
        disciplina.setCodigo(codigo);
    }

    public Disciplina buscar(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                "Informe o código da disciplina."
            );
        }

        for (Disciplina disciplina : disciplinas) {
            if (disciplina.getCodigo().equalsIgnoreCase(codigo)) {
                return disciplina;
            }
        }

        throw new IllegalArgumentException(
            "Disciplina não encontrada."
        );
    }

    @Override
    public void remover(Disciplina disciplina) {
        if (!disciplinas.contains(disciplina)) {
            throw new IllegalArgumentException(
                "Disciplina não encontrada."
            );
        }

        if (!disciplina.getAtividades().isEmpty()) {
            throw new IllegalArgumentException(
                "Remova as atividades vinculadas antes de excluir a disciplina."
            );
        }

        disciplinas.remove(disciplina);
    }

    @Override
    public List<Disciplina> listar() {
        return List.copyOf(disciplinas);
    }

    private void validar(
        String nome,
        String professor,
        String codigo
    ) {
        if (nome == null || nome.isBlank()
                || codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                "Preencha o nome e o código da disciplina."
            );
        }
    }
}

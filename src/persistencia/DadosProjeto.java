package persistencia;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import modelo.Disciplina;
import modelo.Evento;
import modelo.Extracurricular;
import modelo.Projeto;

public class DadosProjeto implements Serializable {
    private static final long serialVersionUID = 1L;
    private List<Disciplina> disciplinas;
    private List<Projeto> projetos;
    private List<Evento> eventos;
    private List<Extracurricular> extracurriculares;

    public DadosProjeto(List<Disciplina> disciplinas, List<Projeto> projetos, List<Evento> eventos) {
        this(disciplinas, projetos, eventos, new ArrayList<Extracurricular>());
    }

    public DadosProjeto(List<Disciplina> disciplinas, List<Projeto> projetos,
                        List<Evento> eventos, List<Extracurricular> extracurriculares) {
        this.disciplinas = disciplinas;
        this.projetos = projetos;
        this.eventos = eventos;
        this.extracurriculares = extracurriculares;
    }

    public List<Disciplina> getDisciplinas() { return disciplinas; }
    public List<Projeto> getProjetos() { return projetos; }
    public List<Evento> getEventos() { return eventos; }
    public List<Extracurricular> getExtracurriculares() {
        return extracurriculares == null ? new ArrayList<Extracurricular>() : extracurriculares;
    }
}

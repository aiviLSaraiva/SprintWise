package persistencia;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import modelo.Disciplina;
import modelo.Evento;
import modelo.Extracurricular;
import modelo.Projeto;

// Reúne as listas do SprintWise em um único objeto para facilitar o salvamento.
public class DadosProjeto implements Serializable {

    // Identificador usado pelo mecanismo de serialização do Java.
    private static final long serialVersionUID = 1L;

    // Dados que precisam continuar disponíveis quando o programa for aberto novamente.
    private List<Disciplina> disciplinas;
    private List<Projeto> projetos;
    private List<Evento> eventos;
    private List<Extracurricular> extracurriculares;

    // Construtor mais simples, usado quando ainda não há atividades extras para informar.
    // Nesse caso, a lista de extracurriculares começa vazia.
    public DadosProjeto(List<Disciplina> disciplinas, List<Projeto> projetos, List<Evento> eventos) {
        this(disciplinas, projetos, eventos, new ArrayList<Extracurricular>());
    }

    // Construtor que recebe todas as listas cadastradas no sistema.
    public DadosProjeto(List<Disciplina> disciplinas, List<Projeto> projetos,
                        List<Evento> eventos, List<Extracurricular> extracurriculares) {
        this.disciplinas = disciplinas;
        this.projetos = projetos;
        this.eventos = eventos;
        this.extracurriculares = extracurriculares;
    }

    // Getters usados para recuperar cada lista quando os dados forem carregados.
    public List<Disciplina> getDisciplinas() { return disciplinas; }
    public List<Projeto> getProjetos() { return projetos; }
    public List<Evento> getEventos() { return eventos; }

    public List<Extracurricular> getExtracurriculares() {
        // Evita devolver null caso o arquivo tenha sido criado sem essa lista.
        return extracurriculares == null ? new ArrayList<Extracurricular>() : extracurriculares;
    }
}

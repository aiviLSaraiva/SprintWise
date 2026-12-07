package modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Componente implements Serializable {
    private static final long serialVersionUID = 1L;
    private String nome;
    private List<Atividade> atividades;

    public Componente(String nome) {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("O nome não pode ser vazio.");
        this.nome = nome;
        this.atividades = new ArrayList<>();
    }


    public String getNome() { return nome; }
    public List<Atividade> getAtividades() { return Collections.unmodifiableList(atividades); }


    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("O nome não pode ser vazio.");
        this.nome = nome;
    }


    public void adicionarAtividade(Atividade atividade) {
        if (atividade == null) throw new IllegalArgumentException("A atividade não pode ser nula.");
        for (Atividade atual : atividades) {
            if (atual != atividade && atual.getTitulo().equalsIgnoreCase(atividade.getTitulo())) {
                throw new IllegalArgumentException("Já existe uma atividade com esse título neste componente.");
            }
        }
        if (!atividades.contains(atividade)) atividades.add(atividade);
    }


    public void removerAtividade(Atividade atividade) {
        if (!atividades.remove(atividade)) throw new IllegalArgumentException("Atividade não encontrada.");
    }


    public void alterarTituloAtividade(Atividade atividade, String titulo) {
        if (!atividades.contains(atividade)) throw new IllegalArgumentException("Atividade não encontrada.");
        if (titulo == null || titulo.isBlank()) throw new IllegalArgumentException("O título não pode ser vazio.");
        for (Atividade atual : atividades) {
            if (atual != atividade && atual.getTitulo().equalsIgnoreCase(titulo)) {
                throw new IllegalArgumentException("Já existe uma atividade com esse título neste componente.");
            }
        }
        atividade.setTitulo(titulo);
    }


    public Atividade buscarAtividade(String titulo) {
        for (Atividade atividade : atividades) {
            if (atividade.getTitulo().equalsIgnoreCase(titulo)) return atividade;
        }
        return null;
    }
}

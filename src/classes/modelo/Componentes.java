package modelo;

import excecoes.*;

import java.util.List;
import java.util.ArrayList;

public abstract class Componentes {
    private String nome;
    private List<Atividade> atividades;

    public Componentes(String nome){
    this.nome = nome;
    this.atividades = new ArrayList<>();
    }

    public String getNome(){
        return this.nome;
    }
    public List<Atividade> getAtividades(){return List.copyOf(this.atividades);}

    public void setNome(String nome) {
        this.nome = nome;}

    public void adicionarAtividade(Atividade atividade) {
        if (atividade == null) {
            throw new IllegalArgumentException("A atividade não pode ser nula.");
        }
        this.atividades.add(atividade);
    }
    public void removerAtividade(Atividade atividade)
            throws AtividadeNaoEncontradaException {
        if (!atividades.remove(atividade)) {
            throw new AtividadeNaoEncontradaException(
                    "A atividade não foi encontrada.");
        }
    }
    public List<Atividade> buscarAtividade(String titulo) {
        List<Atividade> encontradas = new ArrayList<>();
        for (Atividade atividade : atividades) {
            if (atividade.getTitulo().equalsIgnoreCase(titulo)) {
                encontradas.add(atividade);
            }
        }
        return encontradas;
    }
}

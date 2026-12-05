package modelo;

import excecoes.*;

import java.util.List;
import java.util.ArrayList;

public abstract class Componente {
    private String nome;
    private List<Atividade> atividades;

    public Componente(String nome){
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
        for (Atividade existente : atividades) {
            if (existente.getTitulo().equalsIgnoreCase(atividade.getTitulo())) {
                throw new AtividadeDuplicadaException(
                "Já existe uma atividade com esse título neste componente.");
            }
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
    public Atividade buscarAtividade(String titulo)
        throws AtividadeNaoEncontradaException {

    for (Atividade atividade : atividades) {
        if (atividade.getTitulo().equalsIgnoreCase(titulo)) {
            return atividade;
        }
    }
    throw new AtividadeNaoEncontradaException(
        "A atividade não foi encontrada.");
}
}

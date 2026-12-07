package modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Representa algo ao qual atividades podem ser vinculadas, como uma disciplina ou uma atividade extracurricular.
public abstract class Componente implements Serializable {
    private static final long serialVersionUID = 1L;
    private String nome;
    private List<Atividade> atividades;

    public Componente(String nome) {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("O nome não pode ser vazio.");
        this.nome = nome;
        this.atividades = new ArrayList<>();
    }

    // Retorna o nome do componente.

    public String getNome() { return nome; }
    // Retorna uma visão que não permite alterar diretamente a lista de atividades.
    public List<Atividade> getAtividades() { return Collections.unmodifiableList(atividades); }

    // Altera o nome depois de verificar se ele foi preenchido.

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("O nome não pode ser vazio.");
        this.nome = nome;
    }

    // Adiciona uma atividade, impedindo referências nulas e títulos repetidos.

    public void adicionarAtividade(Atividade atividade) {
        if (atividade == null) throw new IllegalArgumentException("A atividade não pode ser nula.");
        for (Atividade atual : atividades) {
            if (atual != atividade && atual.getTitulo().equalsIgnoreCase(atividade.getTitulo())) {
                throw new IllegalArgumentException("Já existe uma atividade com esse título neste componente.");
            }
        }
        if (!atividades.contains(atividade)) atividades.add(atividade);
    }

    // Remove uma atividade vinculada ao componente.

    public void removerAtividade(Atividade atividade) {
        if (!atividades.remove(atividade)) throw new IllegalArgumentException("Atividade não encontrada.");
    }

    // Altera o título de uma atividade, verificando se ela pertence ao componente e se não há repetição.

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

    // Procura uma atividade pelo título e retorna null quando não encontra.

    public Atividade buscarAtividade(String titulo) {
        for (Atividade atividade : atividades) {
            if (atividade.getTitulo().equalsIgnoreCase(titulo)) return atividade;
        }
        return null;
    }
}

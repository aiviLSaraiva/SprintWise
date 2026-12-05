package modelo;

public class Extracurricular extends Componentes{
    private String descricao;

    public Extracurricular(String nome, String descricao){
        super(nome);
        this.descricao = descricao;
    }
    public String getDescricao(){
        return.descricao;
    }
    public void setDescricao(String descricao){
        this.descricao = descricao;
    }
}

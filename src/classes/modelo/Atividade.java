package modelo;

public abstract class Atividade {
        String titulo;
        String descricao;

        public Atividade(String titulo, String descricao){
            this.titulo = titulo;
            this.descricao = descricao;
        }
        public String getTitulo() {
            return titulo;
        }
        public String getDescricao() {
            return descricao;
        }
    }


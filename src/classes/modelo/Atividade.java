package modelo;

public abstract class Atividade {
        String titulo;
        String descricao;
        Componente componente;

        public Atividade(String titulo, String descricao){
            this.titulo = titulo;
            this.descricao = descricao;
            this.componente = componente;
        }
        public String getTitulo() {
            return this.titulo;
        }
        public String getDescricao() {
            return this.descricao;
        }
        public String getComponente() {
            return this.componente;
        }
    }


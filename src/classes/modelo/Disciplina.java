package modelo;

import java.util.List;
import java.util.ArrayList;

    public class Disciplina extends Componentes {
        private String professor;
        private String codigo;

        public Disciplina(String nome, String professor, String codigo){
            super(nome, atividades);
            this.professor = professor;
            this.codigo = codigo;
        }
        public String getProfessor() {
            return professor;
        }
        public String getCodigo() {
            return codigo;
        }
        public void setProfessor(String professor) {
            this.professor = professor;}

        public void setCodigo(String codigo) {
            this.codigo = codigo;
        }
}

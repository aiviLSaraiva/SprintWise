package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

    public class Prova extends Evento {
        private String conteudo;

        public Prova(String titulo, String descricao, LocalDate data, LocalTime hora, Componente componente, String conteudo){
            super(titulo, descricao, data, hora, componente);
            this.conteudo = conteudo;
        }
        public String getConteudo() {
            return conteudo;
        }
    }

package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

    public class Evento extends Atividade {
        private LocalDate data;
        private LocalTime hora;

        public Evento(String titulo, String descricao, LocalDate data, LocalTime hora, Componente componente) {
            super(titulo, descricao, componente);
            this.data = data;
            this.hora = hora;
        }
        public LocalDate getData() {return data;}
        public LocalTime getHora() {return hora;}
    }


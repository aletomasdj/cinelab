package cl.cinelab.model;

/** Comportamiento comun de los equipos que se revisan tecnicamente (C3). */
public interface VerificableTecnico {

    /** @return ficha de texto con los datos que el tecnico debe verificar. */
    String generarFichaVerificacion();

    /** @return true si el equipo, por sus caracteristicas, requiere revision tecnica. */
    boolean requiereRevisionTecnica();
}

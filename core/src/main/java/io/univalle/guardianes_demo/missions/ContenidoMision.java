package io.univalle.guardianes_demo.missions;

import java.util.List;

/** Textos y preguntas de una misión. Todos los números se calculan con las clases de chemistry. */
public interface ContenidoMision {
    String id();

    String titulo();

    List<Dialogo> introduccion();

    List<Pregunta> resolucion();

    List<PaginaEducativa> explicacion();

    List<Pregunta> evaluacion();
}

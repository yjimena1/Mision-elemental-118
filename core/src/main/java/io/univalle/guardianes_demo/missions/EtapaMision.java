package io.univalle.guardianes_demo.missions;

/** Las cinco etapas que tiene cada misión del juego. */
public enum EtapaMision {
    INTRODUCCION("1. Introducción"),
    EXPERIMENTACION("2. Experimentación"),
    RESOLUCION("3. Resolución"),
    EXPLICACION("4. Explicación"),
    EVALUACION("5. Evaluación"),
    COMPLETADA("¡Misión completada!");

    private final String titulo;

    EtapaMision(String titulo) { this.titulo = titulo; }

    public String titulo() { return titulo; }
}

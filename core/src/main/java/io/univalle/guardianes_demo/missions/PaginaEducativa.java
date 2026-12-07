package io.univalle.guardianes_demo.missions;

/** Página corta de la etapa de explicación educativa. */
public final class PaginaEducativa {
    public final String etiqueta;
    public final String titulo;
    public final String[] lineas;

    public PaginaEducativa(String etiqueta, String titulo, String... lineas) {
        this.etiqueta = etiqueta;
        this.titulo = titulo;
        this.lineas = lineas;
    }
}

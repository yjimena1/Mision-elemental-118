package io.univalle.guardianes_demo.progress;

/** Insignias que se obtienen según el progreso del jugador. */
public enum Insignia {
    PRIMER_HALLAZGO("Primer hallazgo", "Descubre tu primer elemento."),
    EXPLORADOR("Explorador", "Descubre 10 elementos."),
    LABORATORIO_RECUPERADO("Laboratorio recuperado", "Completa el Mundo 1."),
    ARQUITECTO_ATOMICO("Arquitecto atómico", "Completa el Mundo 2."),
    EXPLORADOR_PERIODICO("Explorador periódico", "Completa el Mundo 3."),
    INGENIERO_DE_FABRICA("Ingeniero de fábrica", "Completa el Mundo 4."),
    TRES_ESTRELLAS("Mente brillante", "Consigue 3 estrellas en una misión."),
    MAESTRO_DE_ELEMENTOS("Maestro de elementos", "Domina 5 elementos."),
    TABLA_COMPLETA("Tabla completa", "Descubre los 118 elementos.");

    private final String titulo;
    private final String descripcion;

    Insignia(String titulo, String descripcion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
    }

    public String titulo() { return titulo; }
    public String descripcion() { return descripcion; }
}

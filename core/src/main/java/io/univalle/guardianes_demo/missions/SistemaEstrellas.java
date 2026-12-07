package io.univalle.guardianes_demo.missions;

/** Estrellas (1 a 3) según los errores cometidos en resolución y evaluación. */
public final class SistemaEstrellas {
    private SistemaEstrellas() { }

    public static int calcular(int errores) {
        if (errores <= 1) return 3;
        if (errores <= 4) return 2;
        return 1;
    }

    public static int experiencia(int estrellas) { return 100 + 50 * estrellas; }

    public static int monedas(int aciertos, int estrellas) { return aciertos * 5 + estrellas * 10; }
}

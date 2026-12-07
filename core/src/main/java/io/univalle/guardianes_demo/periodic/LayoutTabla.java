package io.univalle.guardianes_demo.periodic;

/**
 * Posición de cada elemento en la tabla periódica de 18 columnas.
 * Filas 1–7: tabla principal. Fila 9: lantánidos (Z 57–71). Fila 10: actínidos (Z 89–103).
 * En la fila 6 y 7, columna 3, se dibujan marcadores "57–71" y "89–103".
 */
public final class LayoutTabla {
    public static final int FILA_LANTANIDOS = 9;
    public static final int FILA_ACTINIDOS = 10;
    public static final int FILAS_TOTALES = 10;
    public static final int COLUMNAS = 18;

    private LayoutTabla() { }

    public static boolean esLantanido(int z) { return z >= 57 && z <= 71; }

    public static boolean esActinido(int z) { return z >= 89 && z <= 103; }

    public static int columna(int z) {
        if (esLantanido(z)) return 3 + (z - 57);
        if (esActinido(z)) return 3 + (z - 89);
        return grupoPrincipal(z);
    }

    public static int fila(int z) {
        if (esLantanido(z)) return FILA_LANTANIDOS;
        if (esActinido(z)) return FILA_ACTINIDOS;
        return periodoDe(z);
    }

    public static int periodoDe(int z) {
        if (z <= 2) return 1;
        if (z <= 10) return 2;
        if (z <= 18) return 3;
        if (z <= 36) return 4;
        if (z <= 54) return 5;
        if (z <= 86) return 6;
        return 7;
    }

    /** Grupo (columna) de los elementos fuera del bloque f. */
    private static int grupoPrincipal(int z) {
        if (z == 1) return 1;
        if (z == 2) return 18;
        int periodo = periodoDe(z);
        int inicio = new int[]{0, 0, 2, 10, 18, 36, 54, 86}[periodo];
        int posicion = z - inicio;
        if (periodo == 2 || periodo == 3) return posicion <= 2 ? posicion : posicion + 10;
        if (periodo == 6 && z >= 72) return posicion - 14;
        if (periodo == 7 && z >= 104) return posicion - 14;
        return posicion;
    }
}

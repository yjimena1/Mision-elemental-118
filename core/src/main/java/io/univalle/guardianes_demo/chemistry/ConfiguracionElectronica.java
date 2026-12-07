package io.univalle.guardianes_demo.chemistry;

import java.util.HashMap;
import java.util.Map;

/**
 * Configuración electrónica de los 118 elementos.
 * Se calcula con el orden de Madelung (regla n+l) y se corrigen las excepciones experimentales conocidas
 * (Cr, Cu, Nb, Mo, Ru, Rh, Pd, Ag, La, Ce, Gd, Pt, Au, Ac, Th, Pa, U, Np, Cm, Lr).
 * Para Z ≥ 104 los valores son predicciones (Rg se toma como 6d¹⁰ 7s¹).
 */
public final class ConfiguracionElectronica {

    private static final String[] SUBNIVELES = {"1s", "2s", "2p", "3s", "3p", "4s", "3d", "4p", "5s", "4d", "5p",
            "6s", "4f", "5d", "6p", "7s", "5f", "6d", "7p"};
    private static final int[] N = {1, 2, 2, 3, 3, 4, 3, 4, 5, 4, 5, 6, 4, 5, 6, 7, 5, 6, 7};
    private static final int[] L = {0, 0, 1, 0, 1, 0, 2, 1, 0, 2, 1, 0, 3, 2, 1, 0, 3, 2, 1};
    private static final int[] Z_GASES = {2, 10, 18, 36, 54, 86};
    private static final String[] SIMBOLO_GASES = {"He", "Ne", "Ar", "Kr", "Xe", "Rn"};
    private static final String SUPERINDICES = "⁰¹²³⁴⁵⁶⁷⁸⁹";
    private static final String LETRAS = "spdf";

    /** Electrones de valencia (subniveles posteriores al gas noble anterior) para las excepciones. */
    private static final Map<Integer, String> EXCEPCIONES = new HashMap<>();

    static {
        EXCEPCIONES.put(24, "3d5 4s1");
        EXCEPCIONES.put(29, "3d10 4s1");
        EXCEPCIONES.put(41, "4d4 5s1");
        EXCEPCIONES.put(42, "4d5 5s1");
        EXCEPCIONES.put(44, "4d7 5s1");
        EXCEPCIONES.put(45, "4d8 5s1");
        EXCEPCIONES.put(46, "4d10");
        EXCEPCIONES.put(47, "4d10 5s1");
        EXCEPCIONES.put(57, "5d1 6s2");
        EXCEPCIONES.put(58, "4f1 5d1 6s2");
        EXCEPCIONES.put(64, "4f7 5d1 6s2");
        EXCEPCIONES.put(78, "4f14 5d9 6s1");
        EXCEPCIONES.put(79, "4f14 5d10 6s1");
        EXCEPCIONES.put(89, "6d1 7s2");
        EXCEPCIONES.put(90, "6d2 7s2");
        EXCEPCIONES.put(91, "5f2 6d1 7s2");
        EXCEPCIONES.put(92, "5f3 6d1 7s2");
        EXCEPCIONES.put(93, "5f4 6d1 7s2");
        EXCEPCIONES.put(96, "5f7 6d1 7s2");
        EXCEPCIONES.put(103, "5f14 7s2 7p1");
        EXCEPCIONES.put(111, "5f14 6d10 7s1");
    }

    private ConfiguracionElectronica() { }

    private static int capacidad(int indice) {
        return 2 * (2 * L[indice] + 1);
    }

    private static int[] llenarMadelung(int electrones) {
        int[] ocupacion = new int[SUBNIVELES.length];
        int restantes = electrones;
        for (int i = 0; i < SUBNIVELES.length && restantes > 0; i++) {
            int cuantos = Math.min(restantes, capacidad(i));
            ocupacion[i] = cuantos;
            restantes -= cuantos;
        }
        return ocupacion;
    }

    private static int indiceGasNobleAnterior(int z) {
        int indice = -1;
        for (int i = 0; i < Z_GASES.length; i++) {
            if (Z_GASES[i] < z) indice = i;
        }
        return indice;
    }

    /** Número de electrones en cada subnivel (orden Madelung) para un átomo neutro. */
    public static int[] ocupacion(int z) {
        validar(z);
        String excepcion = EXCEPCIONES.get(z);
        if (excepcion == null) return llenarMadelung(z);
        int g = indiceGasNobleAnterior(z);
        int[] ocupacion = llenarMadelung(Z_GASES[g]);
        for (String token : excepcion.split(" ")) {
            String nombre = token.substring(0, 2);
            int cantidad = Integer.parseInt(token.substring(2));
            for (int i = 0; i < SUBNIVELES.length; i++) {
                if (SUBNIVELES[i].equals(nombre)) ocupacion[i] = cantidad;
            }
        }
        return ocupacion;
    }


    /**
     * Ocupación de subniveles de un ion o átomo con {@code electrones} electrones y núcleo de {@code z} protones.
     * Cationes: se quitan primero los electrones de la capa más externa (4s antes que 3d en los metales de transición).
     * Aniones: se agregan en el siguiente subnivel libre del orden de llenado.
     */
    public static int[] ocupacionIon(int z, int electrones) {
        int[] ocupacion = ocupacion(z);
        int diferencia = electrones - z;
        while (diferencia < 0) {
            int mejor = -1;
            for (int i = 0; i < ocupacion.length; i++) {
                if (ocupacion[i] == 0) continue;
                if (mejor < 0 || N[i] > N[mejor] || (N[i] == N[mejor] && L[i] > L[mejor])) mejor = i;
            }
            if (mejor < 0) break;
            ocupacion[mejor]--;
            diferencia++;
        }
        while (diferencia > 0) {
            int libre = -1;
            for (int i = 0; i < ocupacion.length; i++) {
                if (ocupacion[i] < capacidad(i)) { libre = i; break; }
            }
            if (libre < 0) break;
            ocupacion[libre]++;
            diferencia--;
        }
        return ocupacion;
    }

    public static int[] electronesPorCapaIon(int z, int electrones) {
        return capasDeOcupacion(ocupacionIon(z, electrones));
    }

    public static String completaIon(int z, int electrones) {
        return formatear(ocupacionIon(z, electrones), 0);
    }

    /** Electrones por capa (n = 1…7), sin ceros finales. Ejemplo: Fe → [2, 8, 14, 2]. */
    public static int[] electronesPorCapa(int z) {
        return capasDeOcupacion(ocupacion(z));
    }

    private static int[] capasDeOcupacion(int[] ocupacion) {
        int[] capas = new int[7];
        for (int i = 0; i < ocupacion.length; i++) capas[N[i] - 1] += ocupacion[i];
        int ultima = capas.length;
        while (ultima > 1 && capas[ultima - 1] == 0) ultima--;
        int[] resultado = new int[ultima];
        System.arraycopy(capas, 0, resultado, 0, ultima);
        return resultado;
    }

    /** Ejemplo: Fe → "1s² 2s² 2p⁶ 3s² 3p⁶ 3d⁶ 4s²". */
    public static String completa(int z) {
        return formatear(ocupacion(z), 0);
    }

    /** Ejemplo: Fe → "[Ar] 3d⁶ 4s²". */
    public static String abreviada(int z) {
        validar(z);
        int g = indiceGasNobleAnterior(z);
        if (g < 0) return completa(z);
        int[] ocupacion = ocupacion(z);
        int[] nucleo = llenarMadelung(Z_GASES[g]);
        for (int i = 0; i < ocupacion.length; i++) ocupacion[i] -= nucleo[i];
        return "[" + SIMBOLO_GASES[g] + "] " + formatear(ocupacion, 0);
    }

    private static String formatear(int[] ocupacion, int ignorado) {
        StringBuilder sb = new StringBuilder();
        for (int n = 1; n <= 7; n++) {
            for (int l = 0; l <= 3; l++) {
                for (int i = 0; i < SUBNIVELES.length; i++) {
                    if (N[i] == n && L[i] == l && ocupacion[i] > 0) {
                        if (sb.length() > 0) sb.append(' ');
                        sb.append(n).append(LETRAS.charAt(l)).append(superindice(ocupacion[i]));
                    }
                }
            }
        }
        return sb.toString();
    }

    private static String superindice(int numero) {
        String texto = Integer.toString(numero);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) sb.append(SUPERINDICES.charAt(texto.charAt(i) - '0'));
        return sb.toString();
    }

    private static void validar(int z) {
        if (z < 1 || z > 118) throw new IllegalArgumentException("Número atómico fuera de rango: " + z);
    }
}

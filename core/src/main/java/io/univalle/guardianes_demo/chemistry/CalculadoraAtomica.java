package io.univalle.guardianes_demo.chemistry;

import java.util.ArrayList;
import java.util.List;

/**
 * Todos los cálculos de estructura atómica del juego (misiones, laboratorio y evaluaciones).
 * Java puro: no depende de Android ni de LibGDX.
 */
public final class CalculadoraAtomica {
    private CalculadoraAtomica() { }

    public static int protones(int numeroAtomico) { return numeroAtomico; }

    public static int electronesNeutro(int numeroAtomico) { return numeroAtomico; }

    /** N = A − Z */
    public static int neutrones(int numeroMasico, int numeroAtomico) {
        int n = numeroMasico - numeroAtomico;
        if (n < 0) throw new IllegalArgumentException("El número másico no puede ser menor que el número atómico");
        return n;
    }

    /** A = Z + N */
    public static int numeroMasico(int protones, int neutrones) { return protones + neutrones; }

    /** Carga neta = protones − electrones */
    public static int carga(int protones, int electrones) { return protones - electrones; }

    /** Masa aproximada en unidades de masa atómica (u): los electrones aportan una masa despreciable. */
    public static int masaAproximada(int protones, int neutrones) { return protones + neutrones; }

    /** Masa aproximada (u) de una fórmula: suma de cantidad × número másico de cada átomo. Ejemplo: H₂O con H-1 y O-16 → 18. */
    public static int masaFormula(int[] numerosMasicos, int[] cantidades) {
        if (numerosMasicos.length != cantidades.length) throw new IllegalArgumentException("Listas de distinto tamaño");
        int total = 0;
        for (int i = 0; i < numerosMasicos.length; i++) total += numerosMasicos[i] * cantidades[i];
        return total;
    }

    public static String describirCarga(int carga) {
        if (carga == 0) return "átomo neutro";
        if (carga > 0) return "catión (+" + carga + ")";
        return "anión (" + carga + ")";
    }

    /** Ejemplo: "Fe-56". */
    public static String notacionIsotopo(Elemento elemento, int numeroMasico) {
        return elemento.simbolo + "-" + numeroMasico;
    }

    /** Compara las cantidades colocadas por el estudiante con el átomo objetivo. */
    public static ResultadoValidacion validar(Atomo objetivo, int protones, int neutrones, int electrones) {
        boolean p = protones == objetivo.protones;
        boolean n = neutrones == objetivo.neutrones;
        boolean e = electrones == objetivo.electrones;
        if (p && n && e) return new ResultadoValidacion(true, true, true, "¡Átomo perfecto! Todas las partículas están en su lugar.");
        StringBuilder sb = new StringBuilder();
        agregarDiferencia(sb, "protones", protones, objetivo.protones);
        agregarDiferencia(sb, "neutrones", neutrones, objetivo.neutrones);
        agregarDiferencia(sb, "electrones", electrones, objetivo.electrones);
        return new ResultadoValidacion(p, n, e, sb.toString().trim());
    }

    private static void agregarDiferencia(StringBuilder sb, String particula, int colocados, int necesarios) {
        if (colocados == necesarios) return;
        if (colocados < necesarios) sb.append("Faltan ").append(necesarios - colocados).append(' ').append(particula).append(". ");
        else sb.append("Sobran ").append(colocados - necesarios).append(' ').append(particula).append(". ");
    }

    /** Desarrollo paso a paso para calcular los neutrones de un isótopo. */
    public static List<String> pasosNeutrones(Elemento elemento, int numeroMasico) {
        int z = elemento.numeroAtomico;
        int n = neutrones(numeroMasico, z);
        List<String> pasos = new ArrayList<>();
        pasos.add("Datos: " + elemento.nombre + " (" + elemento.simbolo + "), Z = " + z + " y A = " + numeroMasico + ".");
        pasos.add("Fórmula: N = A − Z");
        pasos.add("Sustitución: N = " + numeroMasico + " − " + z);
        pasos.add("Resultado: N = " + n + " neutrones.");
        return pasos;
    }

    /** Resumen completo de partículas de un isótopo neutro. */
    public static List<String> pasosAtomoNeutro(Elemento elemento, int numeroMasico) {
        int z = elemento.numeroAtomico;
        Atomo atomo = Atomo.neutroDeIsotopo(z, numeroMasico);
        List<String> pasos = new ArrayList<>();
        pasos.add("Protones = Z = " + atomo.protones);
        pasos.add("Electrones (átomo neutro) = Z = " + atomo.electrones);
        pasos.add("Neutrones = A − Z = " + numeroMasico + " − " + z + " = " + atomo.neutrones);
        pasos.add("Carga = " + atomo.protones + " − " + atomo.electrones + " = " + atomo.carga());
        return pasos;
    }
}

package io.univalle.guardianes_demo.progress;

import com.badlogic.gdx.Preferences;

/**
 * Progreso del estudiante guardado con las preferencias de LibGDX.
 * Elementos descubiertos/dominados, misiones, estrellas, experiencia, monedas, evaluaciones y ajustes.
 */
public final class ProgresoJugador {
    public static final int TOTAL_ELEMENTOS = 118;
    public static final String MISION_MUNDO_1 = "mundo1";
    public static final String MISION_MUNDO_2 = "mundo2";
    public static final String MISION_MUNDO_3 = "mundo3";
    public static final String MISION_MUNDO_4 = "mundo4";
    public static final String[] MISIONES = {MISION_MUNDO_1, MISION_MUNDO_2, MISION_MUNDO_3, MISION_MUNDO_4};
    public static final int XP_POR_NIVEL = 200;

    private static final String K_DESCUBIERTOS = "descubiertos";
    private static final String K_DOMINADOS = "dominados";
    private static final String K_MISIONES = "misiones";
    private static final String K_XP = "xp";
    private static final String K_MONEDAS = "monedas";
    private static final String K_EVALUACIONES = "evaluaciones";
    private static final String K_MUSICA = "volumenMusica";
    private static final String K_EFECTOS = "volumenEfectos";
    private static final String K_CAMARA = "usarCamara";
    private static final String K_ESTRELLAS = "estrellas_";

    private final Preferences prefs;
    private final boolean[] descubiertos = new boolean[TOTAL_ELEMENTOS];
    private final boolean[] dominados = new boolean[TOTAL_ELEMENTOS];

    public ProgresoJugador(Preferences prefs) {
        this.prefs = prefs;
        leerBits(prefs.getString(K_DESCUBIERTOS, ""), descubiertos);
        leerBits(prefs.getString(K_DOMINADOS, ""), dominados);
    }

    private static void leerBits(String texto, boolean[] destino) {
        for (int i = 0; i < destino.length && i < texto.length(); i++) destino[i] = texto.charAt(i) == '1';
    }

    private static String escribirBits(boolean[] origen) {
        StringBuilder sb = new StringBuilder(origen.length);
        for (boolean b : origen) sb.append(b ? '1' : '0');
        return sb.toString();
    }

    // ---------- Elementos ----------
    public boolean estaDescubierto(int z) { return descubiertos[z - 1]; }

    public boolean estaDominado(int z) { return dominados[z - 1]; }

    /** @return true si es la primera vez que se descubre. */
    public boolean descubrir(int z) {
        if (descubiertos[z - 1]) return false;
        descubiertos[z - 1] = true;
        prefs.putString(K_DESCUBIERTOS, escribirBits(descubiertos));
        prefs.flush();
        return true;
    }

    /** Dominar un elemento también lo descubre. @return true si es la primera vez que se domina. */
    public boolean dominar(int z) {
        boolean nuevo = !dominados[z - 1];
        dominados[z - 1] = true;
        descubiertos[z - 1] = true;
        prefs.putString(K_DOMINADOS, escribirBits(dominados));
        prefs.putString(K_DESCUBIERTOS, escribirBits(descubiertos));
        prefs.flush();
        return nuevo;
    }

    public int totalDescubiertos() { return contar(descubiertos); }

    public int totalDominados() { return contar(dominados); }

    private static int contar(boolean[] bits) {
        int total = 0;
        for (boolean b : bits) if (b) total++;
        return total;
    }

    // ---------- Misiones y estrellas ----------
    public boolean misionCompletada(String id) {
        return (";" + prefs.getString(K_MISIONES, "") + ";").contains(";" + id + ";");
    }

    public int estrellas(String id) { return prefs.getInteger(K_ESTRELLAS + id, 0); }

    public int totalEstrellas() {
        int total = 0;
        for (String id : MISIONES) total += estrellas(id);
        return total;
    }

    public int misionesCompletadas() {
        int total = 0;
        for (String id : MISIONES) if (misionCompletada(id)) total++;
        return total;
    }

    /** Registra la misión como completada y conserva la mejor cantidad de estrellas (1 a 3). */
    public void completarMision(String id, int estrellas) {
        if (!misionCompletada(id)) {
            String actuales = prefs.getString(K_MISIONES, "");
            prefs.putString(K_MISIONES, actuales.isEmpty() ? id : actuales + ";" + id);
        }
        if (estrellas > estrellas(id)) prefs.putInteger(K_ESTRELLAS + id, estrellas);
        prefs.flush();
    }

    /** Mundo 1 siempre abierto; cada mundo se abre al completar el anterior. */
    public boolean mundoDesbloqueado(int numeroMundo) {
        switch (numeroMundo) {
            case 1: return true;
            case 2: return misionCompletada(MISION_MUNDO_1);
            case 3: return misionCompletada(MISION_MUNDO_2);
            case 4: return misionCompletada(MISION_MUNDO_3);
            default: return false;
        }
    }

    // ---------- Experiencia, monedas y evaluaciones ----------
    public int experiencia() { return prefs.getInteger(K_XP, 0); }

    public int nivel() { return experiencia() / XP_POR_NIVEL + 1; }

    public int experienciaEnNivel() { return experiencia() % XP_POR_NIVEL; }

    public void sumarExperiencia(int puntos) {
        prefs.putInteger(K_XP, experiencia() + puntos);
        prefs.flush();
    }

    public int monedas() { return prefs.getInteger(K_MONEDAS, 0); }

    public void sumarMonedas(int cantidad) {
        prefs.putInteger(K_MONEDAS, monedas() + cantidad);
        prefs.flush();
    }

    public int evaluacionesRealizadas() { return prefs.getInteger(K_EVALUACIONES, 0); }

    public void registrarEvaluacion() {
        prefs.putInteger(K_EVALUACIONES, evaluacionesRealizadas() + 1);
        prefs.flush();
    }

    // ---------- Ajustes ----------
    public float volumenMusica() { return prefs.getFloat(K_MUSICA, 0.6f); }

    public float volumenEfectos() { return prefs.getFloat(K_EFECTOS, 0.8f); }

    public void guardarVolumenes(float musica, float efectos) {
        prefs.putFloat(K_MUSICA, musica);
        prefs.putFloat(K_EFECTOS, efectos);
        prefs.flush();
    }

    public boolean usarCamara() { return prefs.getBoolean(K_CAMARA, false); }

    public void guardarUsarCamara(boolean usar) {
        prefs.putBoolean(K_CAMARA, usar);
        prefs.flush();
    }

    /** Borra todo el progreso (los ajustes de volumen se conservan). */
    public void reiniciar() {
        float musica = volumenMusica(), efectos = volumenEfectos();
        boolean camara = usarCamara();
        prefs.clear();
        prefs.putFloat(K_MUSICA, musica);
        prefs.putFloat(K_EFECTOS, efectos);
        prefs.putBoolean(K_CAMARA, camara);
        prefs.flush();
        java.util.Arrays.fill(descubiertos, false);
        java.util.Arrays.fill(dominados, false);
    }

    // ---------- Insignias ----------
    public boolean tieneInsignia(Insignia insignia) {
        switch (insignia) {
            case PRIMER_HALLAZGO: return totalDescubiertos() >= 1;
            case EXPLORADOR: return totalDescubiertos() >= 10;
            case LABORATORIO_RECUPERADO: return misionCompletada(MISION_MUNDO_1);
            case ARQUITECTO_ATOMICO: return misionCompletada(MISION_MUNDO_2);
            case EXPLORADOR_PERIODICO: return misionCompletada(MISION_MUNDO_3);
            case INGENIERO_DE_FABRICA: return misionCompletada(MISION_MUNDO_4);
            case TRES_ESTRELLAS:
                for (String id : MISIONES) if (estrellas(id) == 3) return true;
                return false;
            case MAESTRO_DE_ELEMENTOS: return totalDominados() >= 5;
            default: return totalDescubiertos() >= TOTAL_ELEMENTOS;
        }
    }
}

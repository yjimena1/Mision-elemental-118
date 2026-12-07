package io.univalle.guardianes_demo.input;

import io.univalle.guardianes_demo.input.ControlManos.ZonaAltura;
import io.univalle.guardianes_demo.input.ControlManos.ZonaLateral;

/**
 * Transforma puntos corporales (hombros, codos y muñecas) en altura y dirección de las manos.
 * Java puro: se puede probar sin Android.
 *
 * Convenciones de entrada:
 *  - x e y normalizados (0–1), con y creciendo hacia abajo;
 *  - la imagen ya está girada en vertical y espejada (como un espejo), de modo que si el estudiante
 *    mueve las manos hacia SU derecha, x aumenta.
 *
 * La altura se mide respecto de la línea de hombros y se expresa en anchos de hombros, de modo que no
 * depende de la distancia a la cámara.
 */
public final class ConvertidorPostura {
    public static final float UMBRAL_CONFIANZA = 0.5f;
    private static final float ANCHO_HOMBROS_MINIMO = 0.04f;
    private static final float SUAVIZADO = 0.45f;

    // Alturas (en anchos de hombros respecto de la línea de hombros; positivo = por encima).
    private static final float ARRIBA_ENTRA = 0.30f, ARRIBA_SALE = 0.15f;
    private static final float ABAJO_ENTRA = -1.15f, ABAJO_SALE = -1.00f;
    private static final float CENTRO_PECHO = -0.45f, ESCALA_ALTURA = 0.85f;
    // Desplazamiento lateral (en anchos de hombros respecto del centro de los hombros).
    private static final float LATERAL_ENTRA = 0.55f, LATERAL_SALE = 0.35f, ESCALA_LATERAL = 0.9f;

    private boolean inicializado;
    private float alturaSuave;
    private float lateralSuave;
    private ZonaAltura zonaAltura = ZonaAltura.PECHO;
    private ZonaLateral zonaLateral = ZonaLateral.CENTRO;

    public void reiniciar() {
        inicializado = false;
        zonaAltura = ZonaAltura.PECHO;
        zonaLateral = ZonaLateral.CENTRO;
    }

    /** Cualquier parámetro puede ser null si el detector no lo encontró. */
    public ControlManos convertir(PuntoCorporal hombroIzq, PuntoCorporal hombroDer,
                                  PuntoCorporal codoIzq, PuntoCorporal codoDer,
                                  PuntoCorporal munecaIzq, PuntoCorporal munecaDer) {
        if (!confiable(hombroIzq) || !confiable(hombroDer)) {
            reiniciar();
            return ControlManos.AUSENTE;
        }
        float ancho = Math.abs(hombroIzq.x - hombroDer.x);
        if (ancho < ANCHO_HOMBROS_MINIMO) {
            reiniciar();
            return ControlManos.AUSENTE;
        }
        float centroX = (hombroIzq.x + hombroDer.x) / 2f;
        float centroY = (hombroIzq.y + hombroDer.y) / 2f;

        float sumaX = 0f, sumaY = 0f;
        int manos = 0;
        float[] mano = new float[2];
        if (estimarMano(hombroIzq, codoIzq, munecaIzq, mano)) { sumaX += mano[0]; sumaY += mano[1]; manos++; }
        if (estimarMano(hombroDer, codoDer, munecaDer, mano)) { sumaX += mano[0]; sumaY += mano[1]; manos++; }
        if (manos == 0) {
            return new ControlManos(true, false, zonaAltura, zonaLateral, 0f, 0f);
        }
        float alturaRelativa = (centroY - sumaY / manos) / ancho;
        float lateralRelativo = (sumaX / manos - centroX) / ancho;

        if (!inicializado) {
            alturaSuave = alturaRelativa;
            lateralSuave = lateralRelativo;
            inicializado = true;
        } else {
            alturaSuave += SUAVIZADO * (alturaRelativa - alturaSuave);
            lateralSuave += SUAVIZADO * (lateralRelativo - lateralSuave);
        }
        actualizarZonas();
        float alturaNorm = limitar((alturaSuave - CENTRO_PECHO) / ESCALA_ALTURA);
        float lateralNorm = limitar(lateralSuave / ESCALA_LATERAL);
        return new ControlManos(true, true, zonaAltura, zonaLateral, alturaNorm, lateralNorm);
    }

    /**
     * Mano efectiva de un lado: la muñeca si es confiable; si no, se extrapola desde el codo siguiendo
     * la dirección hombro→codo (el antebrazo se supone alineado con el brazo).
     */
    private static boolean estimarMano(PuntoCorporal hombro, PuntoCorporal codo, PuntoCorporal muneca, float[] salida) {
        if (confiable(muneca)) {
            salida[0] = muneca.x;
            salida[1] = muneca.y;
            return true;
        }
        if (confiable(codo)) {
            salida[0] = codo.x + (codo.x - hombro.x) * 0.9f;
            salida[1] = codo.y + (codo.y - hombro.y) * 0.9f;
            return true;
        }
        return false;
    }

    private void actualizarZonas() {
        // Histéresis para evitar parpadeos entre zonas.
        if (zonaAltura == ZonaAltura.ARRIBA) {
            if (alturaSuave < ARRIBA_SALE) zonaAltura = ZonaAltura.PECHO;
        } else if (zonaAltura == ZonaAltura.ABAJO) {
            if (alturaSuave > ABAJO_SALE) zonaAltura = ZonaAltura.PECHO;
        } else if (alturaSuave > ARRIBA_ENTRA) {
            zonaAltura = ZonaAltura.ARRIBA;
        } else if (alturaSuave < ABAJO_ENTRA) {
            zonaAltura = ZonaAltura.ABAJO;
        }
        if (zonaLateral == ZonaLateral.DERECHA) {
            if (lateralSuave < LATERAL_SALE) zonaLateral = ZonaLateral.CENTRO;
        } else if (zonaLateral == ZonaLateral.IZQUIERDA) {
            if (lateralSuave > -LATERAL_SALE) zonaLateral = ZonaLateral.CENTRO;
        } else if (lateralSuave > LATERAL_ENTRA) {
            zonaLateral = ZonaLateral.DERECHA;
        } else if (lateralSuave < -LATERAL_ENTRA) {
            zonaLateral = ZonaLateral.IZQUIERDA;
        }
    }

    private static boolean confiable(PuntoCorporal p) {
        return p != null && p.confianza >= UMBRAL_CONFIANZA;
    }

    private static float limitar(float v) {
        return Math.max(-1f, Math.min(1f, v));
    }
}

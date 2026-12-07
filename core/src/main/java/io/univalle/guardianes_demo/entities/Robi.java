package io.univalle.guardianes_demo.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import io.univalle.guardianes_demo.ui.Estilo;
import io.univalle.guardianes_demo.ui.Recursos;

/** Robi-118, el robot guía del laboratorio. Dibujado con formas, con animación de flotar y parpadear. */
public final class Robi {
    private static final Color CUERPO = new Color(0.55f, 0.85f, 0.95f, 1f);
    private static final Color SOMBRA_CUERPO = new Color(0.30f, 0.55f, 0.72f, 1f);
    private static final Color PANTALLA = new Color(0.05f, 0.10f, 0.20f, 1f);

    private Robi() { }

    /** @param tam tamaño aproximado (ancho) en píxeles; (cx, cy) es el centro. */
    public static void dibujar(Recursos r, float cx, float cy, float tam, float tiempo, boolean hablando) {
        float flota = MathUtils.sin(tiempo * 2.4f) * tam * 0.04f;
        cy += flota;
        float w = tam, h = tam * 0.8f;
        r.circulo(cx, cy - h * 0.62f - flota, tam * 0.28f, Estilo.SOMBRA);
        // antena
        r.linea(cx, cy + h / 2f, cx, cy + h / 2f + tam * 0.18f, tam * 0.03f, SOMBRA_CUERPO);
        r.circulo(cx, cy + h / 2f + tam * 0.2f, tam * 0.06f, hablando && MathUtils.sin(tiempo * 14f) > 0 ? Estilo.DORADO : Estilo.NARANJA);
        // cuerpo
        r.panel(cx - w / 2f, cy - h / 2f - tam * 0.03f, w, h, SOMBRA_CUERPO);
        r.panel(cx - w / 2f, cy - h / 2f, w, h, CUERPO);
        // pantalla-cara
        r.panel(cx - w * 0.38f, cy - h * 0.28f, w * 0.76f, h * 0.62f, PANTALLA);
        boolean parpadeo = (tiempo % 4f) > 3.85f;
        float ojoR = tam * 0.075f;
        float ojoH = parpadeo ? ojoR * 0.25f : ojoR;
        r.circulo(cx - w * 0.17f, cy + h * 0.06f, ojoR, Estilo.CIAN);
        r.circulo(cx + w * 0.17f, cy + h * 0.06f, ojoR, Estilo.CIAN);
        if (parpadeo) {
            r.rect(cx - w * 0.17f - ojoR - 1f, cy + h * 0.06f - ojoR, ojoR * 2f + 2f, ojoR - ojoH, PANTALLA);
            r.rect(cx + w * 0.17f - ojoR - 1f, cy + h * 0.06f - ojoR, ojoR * 2f + 2f, ojoR - ojoH, PANTALLA);
        }
        // boca
        float abre = hablando ? (MathUtils.sin(tiempo * 16f) * 0.5f + 0.5f) : 0.1f;
        r.panel(cx - w * 0.10f, cy - h * 0.16f, w * 0.20f, tam * (0.02f + 0.04f * abre), Estilo.CIAN);
        // detalle "118" en el pecho
        r.restaurarColor();
    }
}

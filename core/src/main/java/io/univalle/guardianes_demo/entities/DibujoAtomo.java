package io.univalle.guardianes_demo.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import io.univalle.guardianes_demo.ui.Estilo;
import io.univalle.guardianes_demo.ui.Recursos;

/** Representación visual del átomo: núcleo con protones y neutrones, capas y electrones en órbita. */
public final class DibujoAtomo {
    public static final Color PROTON = new Color(0.95f, 0.30f, 0.32f, 1f);
    public static final Color NEUTRON = new Color(0.68f, 0.72f, 0.80f, 1f);
    public static final Color ELECTRON = new Color(0.35f, 0.66f, 1f, 1f);
    private static final Color ORBITA = new Color(0.55f, 0.75f, 1f, 0.28f);
    private static final Color BRILLO = new Color(1f, 1f, 1f, 0.5f);
    private static final int SEGMENTOS = 56;
    private static final float[] COS = new float[SEGMENTOS + 1];
    private static final float[] SEN = new float[SEGMENTOS + 1];

    static {
        for (int i = 0; i <= SEGMENTOS; i++) {
            COS[i] = MathUtils.cos(MathUtils.PI2 * i / SEGMENTOS);
            SEN[i] = MathUtils.sin(MathUtils.PI2 * i / SEGMENTOS);
        }
    }

    private DibujoAtomo() { }

    /** Radio de la capa {@code indice} (0 = la más interna) entre el núcleo y el borde exterior. */
    public static float radioCapa(int indice, int totalCapas, float radioNucleo, float radioExterno) {
        float interno = radioNucleo * 1.45f;
        int n = Math.max(1, totalCapas);
        return interno + (indice + 1) * (radioExterno - interno) / n;
    }

    /**
     * @param capas electrones por capa a dibujar (puede ser un arreglo vacío).
     * @param radioNucleo radio máximo que puede ocupar el núcleo.
     */
    public static void dibujar(Recursos r, float cx, float cy, int protones, int neutrones, int[] capas,
                               float tiempo, float radioNucleo, float radioExterno) {
        int nCapas = capas.length;
        // órbitas
        for (int i = 0; i < nCapas; i++) {
            float radio = radioCapa(i, nCapas, radioNucleo, radioExterno);
            for (int s = 0; s < SEGMENTOS; s++) {
                r.linea(cx + COS[s] * radio, cy + SEN[s] * radio, cx + COS[s + 1] * radio, cy + SEN[s + 1] * radio, 3f, ORBITA);
            }
        }
        // electrones
        for (int i = 0; i < nCapas; i++) {
            float radio = radioCapa(i, nCapas, radioNucleo, radioExterno);
            int cantidad = capas[i];
            float velocidad = 0.9f / (1f + i * 0.55f);
            for (int j = 0; j < cantidad; j++) {
                float ang = tiempo * velocidad * (i % 2 == 0 ? 1f : -1f) + MathUtils.PI2 * j / Math.max(1, cantidad);
                float ex = cx + MathUtils.cos(ang) * radio, ey = cy + MathUtils.sin(ang) * radio;
                r.circulo(ex, ey, 17f, ELECTRON, 0.35f);
                r.circulo(ex, ey, 11f, ELECTRON);
                r.circulo(ex - 3f, ey + 3f, 3.5f, BRILLO);
            }
        }
        dibujarNucleo(r, cx, cy, protones, neutrones, radioNucleo);
    }

    public static void dibujarNucleo(Recursos r, float cx, float cy, int protones, int neutrones, float radioMax) {
        int total = protones + neutrones;
        r.circulo(cx, cy, radioMax * 1.12f, Estilo.NARANJA, 0.10f);
        if (total <= 0) {
            r.restaurarColor();
            return;
        }
        float paso = Math.min(16f, radioMax / (float) Math.sqrt(total + 1));
        float radioParticula = Math.max(4f, paso * 0.62f);
        for (int k = 0; k < total; k++) {
            float dist = paso * (float) Math.sqrt(k + 0.5f);
            float ang = k * 2.39996f;
            boolean esProton = (long) (k + 1) * protones / total > (long) k * protones / total;
            r.circulo(cx + MathUtils.cos(ang) * dist, cy + MathUtils.sin(ang) * dist, radioParticula,
                    esProton ? PROTON : NEUTRON);
        }
        r.restaurarColor();
    }
}

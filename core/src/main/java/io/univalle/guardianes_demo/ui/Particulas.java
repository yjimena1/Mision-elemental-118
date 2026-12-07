package io.univalle.guardianes_demo.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;

/** Sistema de partículas con arreglos fijos (sin crear objetos mientras se juega). */
public final class Particulas {
    private static final int MAX = 360;
    private final float[] x = new float[MAX], y = new float[MAX], vx = new float[MAX], vy = new float[MAX];
    private final float[] vida = new float[MAX], vidaMax = new float[MAX], tam = new float[MAX];
    private final float[] r = new float[MAX], g = new float[MAX], b = new float[MAX];
    private int siguiente;
    private final Color color = new Color();

    /** Explosión de chispas de un color. */
    public void explosion(float cx, float cy, int cantidad, Color base, float velocidad, float tamano) {
        for (int i = 0; i < cantidad; i++) {
            int k = siguiente;
            siguiente = (siguiente + 1) % MAX;
            float ang = MathUtils.random(MathUtils.PI2);
            float v = velocidad * MathUtils.random(0.35f, 1f);
            x[k] = cx; y[k] = cy;
            vx[k] = MathUtils.cos(ang) * v;
            vy[k] = MathUtils.sin(ang) * v + velocidad * 0.25f;
            vidaMax[k] = vida[k] = MathUtils.random(0.6f, 1.2f);
            tam[k] = tamano * MathUtils.random(0.6f, 1.2f);
            r[k] = base.r; g[k] = base.g; b[k] = base.b;
        }
    }

    /** Lluvia de confeti multicolor (misión completada, descubrimientos). */
    public void celebracion(float cx, float cy, int cantidad) {
        for (int i = 0; i < cantidad; i++) {
            int k = siguiente;
            siguiente = (siguiente + 1) % MAX;
            x[k] = cx + MathUtils.random(-120f, 120f);
            y[k] = cy;
            vx[k] = MathUtils.random(-260f, 260f);
            vy[k] = MathUtils.random(250f, 700f);
            vidaMax[k] = vida[k] = MathUtils.random(1.0f, 1.8f);
            tam[k] = MathUtils.random(8f, 16f);
            int c = MathUtils.random(4);
            r[k] = c == 0 ? 1f : c == 1 ? 0.3f : c == 2 ? 1f : c == 3 ? 0.5f : 0.3f;
            g[k] = c == 0 ? 0.82f : c == 1 ? 0.86f : c == 2 ? 0.4f : c == 3 ? 0.9f : 0.5f;
            b[k] = c == 0 ? 0.25f : c == 1 ? 0.9f : c == 2 ? 0.5f : c == 3 ? 0.4f : 1f;
        }
    }

    public void actualizar(float dt) {
        for (int i = 0; i < MAX; i++) {
            if (vida[i] <= 0f) continue;
            vida[i] -= dt;
            vy[i] -= 620f * dt;
            x[i] += vx[i] * dt;
            y[i] += vy[i] * dt;
        }
    }

    public void dibujar(Recursos rec) {
        for (int i = 0; i < MAX; i++) {
            if (vida[i] <= 0f) continue;
            float f = vida[i] / vidaMax[i];
            color.set(r[i], g[i], b[i], f);
            rec.circulo(x[i], y[i], tam[i] * (0.4f + 0.6f * f), color);
        }
        rec.restaurarColor();
    }
}

package io.univalle.guardianes_demo.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

/** Deslizador táctil con valores enteros. */
public final class Deslizador {
    public final Rectangle pista = new Rectangle();
    private final int minimo, maximo;
    private int valor;
    private boolean arrastrando;
    private final Rectangle zonaToque = new Rectangle();

    public Deslizador(float x, float y, float ancho, int minimo, int maximo, int valorInicial) {
        pista.set(x, y, ancho, 18f);
        zonaToque.set(x - 30f, y - 40f, ancho + 60f, 98f);
        this.minimo = minimo;
        this.maximo = maximo;
        this.valor = valorInicial;
    }

    public int valor() { return valor; }

    public void establecer(int v) { valor = MathUtils.clamp(v, minimo, maximo); }

    public boolean toque(float x, float y) {
        if (!zonaToque.contains(x, y)) return false;
        arrastrando = true;
        arrastre(x);
        return true;
    }

    public void arrastre(float x) {
        if (!arrastrando) return;
        float t = MathUtils.clamp((x - pista.x) / pista.width, 0f, 1f);
        valor = minimo + Math.round(t * (maximo - minimo));
    }

    public void soltar() { arrastrando = false; }

    public boolean arrastrando() { return arrastrando; }

    public void dibujar(Recursos r, Color color) {
        r.panel(pista.x, pista.y, pista.width, pista.height, Estilo.GRIS);
        float t = (valor - minimo) / (float) Math.max(1, maximo - minimo);
        float ancho = Math.max(pista.height, pista.width * t);
        r.panel(pista.x, pista.y, ancho, pista.height, color);
        float cx = pista.x + pista.width * t, cy = pista.y + pista.height / 2f;
        r.circulo(cx, cy + 2f, 34f, Estilo.SOMBRA);
        r.circulo(cx, cy, 32f, Estilo.BLANCO);
        r.circulo(cx, cy, 22f, color);
        r.restaurarColor();
    }
}

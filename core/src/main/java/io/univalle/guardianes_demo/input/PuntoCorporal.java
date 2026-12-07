package io.univalle.guardianes_demo.input;

/** Punto del cuerpo en coordenadas normalizadas (0–1) de la imagen ya girada en vertical y en modo espejo. */
public final class PuntoCorporal {
    public final float x;
    public final float y;
    public final float confianza;

    public PuntoCorporal(float x, float y, float confianza) {
        this.x = x;
        this.y = y;
        this.confianza = confianza;
    }
}

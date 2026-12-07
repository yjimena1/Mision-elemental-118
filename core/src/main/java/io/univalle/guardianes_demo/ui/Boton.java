package io.univalle.guardianes_demo.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Rectangle;

/** Botón táctil grande con texto, sombra y efecto de pulsación. */
public final class Boton {
    public final Rectangle area;
    public String texto;
    public Color color;
    public boolean habilitado = true;
    private final Color claro = new Color();
    private final Color oscuro = new Color();
    private final Color pulsado = new Color();

    public Boton(float x, float y, float ancho, float alto, String texto, Color color) {
        this.area = new Rectangle(x, y, ancho, alto);
        this.texto = texto;
        this.color = color;
    }

    public boolean contiene(float x, float y) { return habilitado && area.contains(x, y); }

    public void dibujar(Recursos r, boolean presionado) {
        dibujar(r, presionado, r.fM);
    }

    public void dibujar(Recursos r, boolean presionado, BitmapFont fuente) {
        float desplazamiento = presionado ? 5f : 0f;
        Color base = habilitado ? color : Estilo.GRIS;
        oscuro.set(base).mul(0.55f, 0.55f, 0.55f, 1f);
        claro.set(base).lerp(Color.WHITE, 0.25f);
        r.panel(area.x, area.y - 8f + desplazamiento, area.width, area.height, oscuro);
        r.panel(area.x, area.y - desplazamiento, area.width, area.height, presionado ? pulsado.set(base).mul(0.9f, 0.9f, 0.9f, 1f) : base);
        r.rect(area.x + 18f, area.y + area.height - 16f - desplazamiento, area.width - 36f, 4f, claro, 0.55f);
        r.restaurarColor();
        r.textoCentrado(fuente, texto, area.x + area.width / 2f, area.y + area.height / 2f - desplazamiento,
                habilitado ? Estilo.BLANCO : Estilo.TEXTO_SUAVE);
    }
}

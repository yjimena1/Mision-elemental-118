package io.univalle.guardianes_demo.animations;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import io.univalle.guardianes_demo.ui.Recursos;

/**
 * Controla las animaciones diferenciadas del Zorro Científico:
 * quieto, caminar, saltar, descubrir un elemento y celebrar una misión.
 */
public final class AnimacionZorro {
    public enum Estado { QUIETO, CAMINAR, SALTAR, DESCUBRIR, CELEBRAR }

    private static final float DURACION_DESCUBRIR = 0.9f;

    private final Recursos rec;
    private Estado estado = Estado.QUIETO;
    private float tiempoEstado;

    public AnimacionZorro(Recursos rec) { this.rec = rec; }

    public Estado estado() { return estado; }

    public void establecer(Estado nuevo) {
        if (nuevo != estado) {
            estado = nuevo;
            tiempoEstado = 0f;
        }
    }

    public void actualizar(float dt) { tiempoEstado += dt; }

    /** true mientras dura la animación de descubrimiento (no se interrumpe con caminar). */
    public boolean ocupadoDescubriendo() {
        return estado == Estado.DESCUBRIR && tiempoEstado < DURACION_DESCUBRIR;
    }

    /**
     * Dibuja al zorro con los pies en (x, y), centrado en x. {@code altura} es la altura en pantalla de un fotograma de caminar.
     */
    public void dibujar(float x, float y, float altura, boolean mirandoDerecha) {
        TextureRegion frame;
        float escalaY = 1f, escalaX = 1f, saltito = 0f;
        float escala = altura / rec.zorroCaminar.getKeyFrame(0f).getRegionHeight();
        switch (estado) {
            case CAMINAR:
                frame = rec.zorroCaminar.getKeyFrame(tiempoEstado);
                break;
            case SALTAR:
                frame = rec.zorroSaltar.getKeyFrame(tiempoEstado);
                break;
            case DESCUBRIR:
                frame = rec.zorroDescubrir.getKeyFrame(Math.min(tiempoEstado, 0.84f));
                break;
            case CELEBRAR:
                frame = rec.zorroSaltar.getKeyFrame(tiempoEstado);
                saltito = Math.abs(MathUtils.sin(tiempoEstado * 7f)) * altura * 0.35f;
                break;
            default:
                frame = rec.zorroQuieto;
                float respira = MathUtils.sin(tiempoEstado * 3f);
                escalaY = 1f + 0.018f * respira;
                escalaX = 1f - 0.008f * respira;
                break;
        }
        float w = frame.getRegionWidth() * escala * escalaX;
        float h = frame.getRegionHeight() * escala * escalaY;
        float dibujoX = mirandoDerecha ? x - w / 2f : x + w / 2f;
        rec.batch.setColor(1f, 1f, 1f, 1f);
        rec.batch.draw(frame, dibujoX, y + saltito, mirandoDerecha ? w : -w, h);
    }
}

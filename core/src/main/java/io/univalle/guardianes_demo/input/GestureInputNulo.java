package io.univalle.guardianes_demo.input;

/** Implementación para plataformas sin cámara (escritorio): el juego usa solo controles táctiles o de teclado. */
public final class GestureInputNulo implements GestureInput {
    @Override public Estado estado() { return Estado.NO_DISPONIBLE; }

    @Override public String mensajeEstado() { return "Cámara no disponible en esta plataforma. Usa los botones."; }

    @Override public void activar() { }

    @Override public void desactivar() { }

    @Override public ControlManos controlActual() { return ControlManos.AUSENTE; }
}

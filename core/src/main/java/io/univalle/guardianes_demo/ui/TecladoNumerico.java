package io.univalle.guardianes_demo.ui;

import com.badlogic.gdx.math.Rectangle;

/** Teclado numérico propio del juego (nunca se abre el teclado del sistema Android). */
public final class TecladoNumerico {
    public static final int BORRAR = 10;
    public static final int ACEPTAR = 11;
    public static final int NINGUNA = -1;

    private final Rectangle area = new Rectangle();
    private final Rectangle[] teclas = new Rectangle[12];
    private final StringBuilder buffer = new StringBuilder();
    private final int maxDigitos;

    public TecladoNumerico(float x, float y, float ancho, float alto, int maxDigitos) {
        this.maxDigitos = maxDigitos;
        area.set(x, y, ancho, alto);
        float gap = 12f;
        float w = (ancho - gap * 2f) / 3f, h = (alto - gap * 3f) / 4f;
        for (int fila = 0; fila < 4; fila++) {
            for (int col = 0; col < 3; col++) {
                teclas[fila * 3 + col] = new Rectangle(x + col * (w + gap), y + alto - (fila + 1) * h - fila * gap, w, h);
            }
        }
    }

    /** Código de la tecla en el índice visual (0–11): 1-9 en las tres primeras filas, luego borrar, 0, aceptar. */
    private static int codigoDeIndice(int i) {
        if (i < 9) return i + 1;
        if (i == 9) return BORRAR;
        if (i == 10) return 0;
        return ACEPTAR;
    }

    /** Devuelve el dígito (0–9), BORRAR, ACEPTAR o NINGUNA según el toque. Aplica los dígitos y el borrado al buffer. */
    public int toque(float x, float y) {
        for (int i = 0; i < teclas.length; i++) {
            if (teclas[i].contains(x, y)) {
                int codigo = codigoDeIndice(i);
                if (codigo <= 9) escribirDigito(codigo);
                else if (codigo == BORRAR) borrar();
                return codigo;
            }
        }
        return NINGUNA;
    }

    public void escribirDigito(int d) {
        if (buffer.length() < maxDigitos) buffer.append(d);
    }

    public void borrar() {
        if (buffer.length() > 0) buffer.setLength(buffer.length() - 1);
    }

    public void limpiar() { buffer.setLength(0); }

    public boolean vacio() { return buffer.length() == 0; }

    public int valor() { return buffer.length() == 0 ? 0 : Integer.parseInt(buffer.toString()); }

    public String texto() { return buffer.toString(); }

    public void dibujar(Recursos r, int teclaPresionada) {
        for (int i = 0; i < teclas.length; i++) {
            int codigo = codigoDeIndice(i);
            Rectangle t = teclas[i];
            boolean pulsada = codigo == teclaPresionada;
            float dy = pulsada ? 4f : 0f;
            r.panel(t.x, t.y - 6f + dy, t.width, t.height, Estilo.SOMBRA);
            r.panel(t.x, t.y - dy, t.width, t.height, codigo == ACEPTAR ? Estilo.VERDE : codigo == BORRAR ? Estilo.NARANJA : Estilo.AZUL);
            String etiqueta = codigo == ACEPTAR ? "OK" : codigo == BORRAR ? "←" : Integer.toString(codigo);
            r.textoCentrado(r.fL, etiqueta, t.x + t.width / 2f, t.y + t.height / 2f - dy, Estilo.BLANCO);
        }
        r.restaurarColor();
    }
}

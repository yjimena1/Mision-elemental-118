package io.univalle.guardianes_demo.screens;

import com.badlogic.gdx.graphics.Color;
import io.univalle.guardianes_demo.Main;
import io.univalle.guardianes_demo.progress.ProgresoJugador;
import io.univalle.guardianes_demo.scenes.Mundo;
import io.univalle.guardianes_demo.ui.Boton;
import io.univalle.guardianes_demo.ui.Estilo;

/** Selección de mundos con estrellas, candados y mundos próximos. */
public final class PantallaMundos extends PantallaBase {
    private static final float ANCHO_TARJETA = 420f, ALTO_TARJETA = 700f, SEPARACION = 40f;
    private final Boton volver;
    private final Boton[] jugar = new Boton[4];
    private String mensaje = "";
    private float tiempoMensaje;
    private final Color tarjeta = new Color();

    public PantallaMundos(Main juego) {
        super(juego);
        volver = crearBotonVolver();
        float inicio = (Estilo.ANCHO - (4 * ANCHO_TARJETA + 3 * SEPARACION)) / 2f;
        for (int i = 0; i < 4; i++) {
            jugar[i] = new Boton(inicio + i * (ANCHO_TARJETA + SEPARACION) + 30, 160, ANCHO_TARJETA - 60, 84, "JUGAR", Estilo.VERDE);
        }
    }

    private float xTarjeta(int i) {
        return (Estilo.ANCHO - (4 * ANCHO_TARJETA + 3 * SEPARACION)) / 2f + i * (ANCHO_TARJETA + SEPARACION);
    }

    @Override
    protected void actualizar(float dt) { tiempoMensaje = Math.max(0f, tiempoMensaje - dt); }

    @Override
    protected void dibujar() {
        dibujarFondoLaboratorio(0.7f);
        dibujarTitulo("MUNDOS");
        volver.dibujar(rec, volver == botonPresionado);
        ProgresoJugador p = juego.progreso;
        Mundo[] mundos = Mundo.values();
        for (int i = 0; i < mundos.length; i++) {
            Mundo m = mundos[i];
            boolean abierto = m.disponible && p.mundoDesbloqueado(m.numero);
            float x = xTarjeta(i), y = 150;
            rec.panel(x, y - 8, ANCHO_TARJETA, ALTO_TARJETA, Estilo.SOMBRA);
            rec.panel(x, y, ANCHO_TARJETA, ALTO_TARJETA, Estilo.PANEL);
            tarjeta.set(m.color);
            if (!abierto) tarjeta.mul(0.45f, 0.45f, 0.45f, 1f);
            rec.panel(x, y + ALTO_TARJETA - 130, ANCHO_TARJETA, 130, tarjeta);
            rec.restaurarColor();
            rec.textoCentrado(rec.fXL, Integer.toString(m.numero), x + 90, y + ALTO_TARJETA - 65, Estilo.BLANCO);
            rec.textoEnvuelto(rec.fS, "MUNDO " + m.numero, x + 160, y + ALTO_TARJETA - 40, ANCHO_TARJETA - 180, Estilo.BLANCO);
            float alto = rec.textoEnvuelto(rec.fS, m.titulo, x + 24, y + ALTO_TARJETA - 160, ANCHO_TARJETA - 48, Estilo.DORADO);
            rec.textoEnvuelto(rec.fS, m.descripcion, x + 24, y + ALTO_TARJETA - 180 - alto, ANCHO_TARJETA - 48, Estilo.TEXTO_SUAVE);
            if (!m.disponible) {
                dibujarCandado(x + ANCHO_TARJETA / 2f, y + 330);
                rec.textoCentrado(rec.fM, "PRÓXIMAMENTE", x + ANCHO_TARJETA / 2f, y + 230, Estilo.NARANJA);
                jugar[i].habilitado = false;
                jugar[i].texto = "PRÓXIMAMENTE";
            } else if (!abierto) {
                dibujarCandado(x + ANCHO_TARJETA / 2f, y + 330);
                rec.textoEnvuelto(rec.fS, "Completa el Mundo " + (m.numero - 1) + " para abrirlo.", x + 24, y + 270, ANCHO_TARJETA - 48, Estilo.TEXTO_SUAVE, com.badlogic.gdx.utils.Align.center);
                jugar[i].habilitado = false;
                jugar[i].texto = "BLOQUEADO";
            } else {
                int estrellas = p.estrellas(ProgresoJugador.MISIONES[m.numero - 1]);
                for (int s = 0; s < 3; s++) {
                    rec.textoCentrado(rec.fL, "★", x + ANCHO_TARJETA / 2f - 70 + s * 70, y + 300, s < estrellas ? Estilo.DORADO : Estilo.GRIS);
                }
                rec.textoCentrado(rec.fS, estrellas > 0 ? "Misión completada" : "Misión pendiente", x + ANCHO_TARJETA / 2f, y + 230, Estilo.TEXTO_SUAVE);
                jugar[i].habilitado = true;
                jugar[i].texto = estrellas > 0 ? "REPETIR" : "JUGAR";
            }
            jugar[i].dibujar(rec, jugar[i] == botonPresionado);
        }
        if (tiempoMensaje > 0f) {
            rec.panel(260, 52, 1400, 80, Estilo.PANEL_CLARO);
            rec.restaurarColor();
            rec.textoCentrado(rec.fS, mensaje, Estilo.ANCHO / 2f, 92, Estilo.BLANCO);
        }
    }

    private void dibujarCandado(float cx, float cy) {
        rec.circulo(cx, cy + 40, 44, Estilo.TEXTO_SUAVE);
        rec.circulo(cx, cy + 40, 28, Estilo.PANEL);
        rec.panel(cx - 56, cy - 40, 112, 90, Estilo.TEXTO_SUAVE);
        rec.circulo(cx, cy, 10, Estilo.PANEL);
        rec.restaurarColor();
    }

    @Override
    protected void alTocar(float x, float y, int puntero) {
        botonPresionado = null;
        if (volver.contiene(x, y)) botonPresionado = volver;
        for (Boton b : jugar) if (b.contiene(x, y)) botonPresionado = b;
        if (botonPresionado != null) sonido("toque");
        else {
            // Tocar una tarjeta bloqueada explica por qué.
            Mundo[] mundos = Mundo.values();
            for (int i = 0; i < mundos.length; i++) {
                float tx = xTarjeta(i);
                if (x >= tx && x <= tx + ANCHO_TARJETA && y >= 150 && y <= 150 + ALTO_TARJETA) {
                    if (!mundos[i].disponible) mostrar("Este mundo ya está preparado y se abrirá en una próxima versión.");
                    else if (!juego.progreso.mundoDesbloqueado(mundos[i].numero)) mostrar("Completa el mundo anterior para abrirlo.");
                }
            }
        }
    }

    private void mostrar(String texto) {
        mensaje = texto;
        tiempoMensaje = 3f;
    }

    @Override
    protected void alSoltar(float x, float y, int puntero) {
        Boton b = botonPresionado;
        if (b == null || !b.contiene(x, y)) return;
        if (b == volver) juego.irA(new PantallaMenu(juego));
        else if (b == jugar[0]) juego.irA(new PantallaMundoLaboratorio(juego));
        else if (b == jugar[1]) juego.irA(new PantallaMundoAtomico(juego));
        else if (b == jugar[2]) juego.irA(new PantallaMundoPeriodico(juego));
        else if (b == jugar[3]) juego.irA(new PantallaMundoFabrica(juego));
    }

    @Override
    protected void alAtras() { juego.irA(new PantallaMenu(juego)); }
}

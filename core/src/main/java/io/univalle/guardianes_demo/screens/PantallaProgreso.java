package io.univalle.guardianes_demo.screens;

import com.badlogic.gdx.graphics.Color;
import io.univalle.guardianes_demo.Main;
import io.univalle.guardianes_demo.progress.Insignia;
import io.univalle.guardianes_demo.progress.ProgresoJugador;
import io.univalle.guardianes_demo.ui.Boton;
import io.univalle.guardianes_demo.ui.Estilo;

/** MI PROGRESO: nivel, experiencia, estrellas, elementos, misiones, evaluaciones e insignias. */
public final class PantallaProgreso extends PantallaBase {
    private final Boton volver;
    private final Color tmp = new Color();

    public PantallaProgreso(Main juego) {
        super(juego);
        volver = crearBotonVolver();
    }

    @Override
    protected void actualizar(float dt) { }

    private void estadistica(String etiqueta, String valor, float x, float y) {
        rec.panel(x, y, 520, 130, Estilo.PANEL_CLARO);
        rec.restaurarColor();
        rec.texto(rec.fS, etiqueta, x + 24, y + 112, Estilo.TEXTO_SUAVE);
        rec.texto(rec.fL, valor, x + 24, y + 70, Estilo.BLANCO);
    }

    @Override
    protected void dibujar() {
        ProgresoJugador p = juego.progreso;
        dibujarFondoLaboratorio(0.75f);
        dibujarTitulo("MI PROGRESO");
        volver.dibujar(rec, volver == botonPresionado);

        rec.panel(90, 740, 1740, 200, Estilo.PANEL);
        rec.restaurarColor();
        rec.texto(rec.fL, "Nivel " + p.nivel(), 130, 910, Estilo.DORADO);
        rec.texto(rec.fS, "Experiencia: " + p.experienciaEnNivel() + " / " + ProgresoJugador.XP_POR_NIVEL + "  (total " + p.experiencia() + ")", 130, 830, Estilo.TEXTO_SUAVE);
        rec.rect(130, 770, 1660, 22, Estilo.GRIS);
        rec.rect(130, 770, 1660f * p.experienciaEnNivel() / ProgresoJugador.XP_POR_NIVEL, 22, Estilo.VERDE);
        rec.restaurarColor();

        estadistica("Elementos descubiertos", p.totalDescubiertos() + " / 118", 90, 580);
        estadistica("Elementos dominados", p.totalDominados() + " / 118", 700, 580);
        estadistica("Estrellas obtenidas", p.totalEstrellas() + " / 12", 1310, 580);
        estadistica("Misiones completadas", p.misionesCompletadas() + " / 4", 90, 430);
        estadistica("Evaluaciones realizadas", Integer.toString(p.evaluacionesRealizadas()), 700, 430);
        estadistica("Monedas", Integer.toString(p.monedas()), 1310, 430);

        rec.texto(rec.fM, "Insignias", 90, 410, Estilo.BLANCO);
        Insignia[] insignias = Insignia.values();
        float sep = 12, ancho = (1740f - sep * (insignias.length - 1)) / insignias.length;
        for (int i = 0; i < insignias.length; i++) {
            float x = 90 + i * (ancho + sep), y = 90;
            boolean tiene = p.tieneInsignia(insignias[i]);
            rec.panel(x, y, ancho, 230, tiene ? Estilo.PANEL_CLARO : Estilo.PANEL);
            tmp.set(tiene ? Estilo.DORADO : Estilo.GRIS);
            rec.circulo(x + ancho / 2f, y + 160, 40, tmp);
            rec.restaurarColor();
            rec.textoCentrado(rec.fM, tiene ? "★" : "?", x + ancho / 2f, y + 160, tiene ? Estilo.FONDO : Estilo.TEXTO_SUAVE);
            rec.textoEnvuelto(rec.fS, insignias[i].titulo(), x + 8, y + 108, ancho - 16, tiene ? Estilo.BLANCO : Estilo.TEXTO_SUAVE, com.badlogic.gdx.utils.Align.center);
        }
        rec.restaurarColor();
    }

    @Override
    protected void alTocar(float x, float y, int puntero) {
        botonPresionado = volver.contiene(x, y) ? volver : null;
        if (botonPresionado != null) sonido("toque");
    }

    @Override
    protected void alSoltar(float x, float y, int puntero) {
        if (botonPresionado == volver && volver.contiene(x, y)) alAtras();
    }

    @Override
    protected void alAtras() { juego.irA(new PantallaMenu(juego)); }
}

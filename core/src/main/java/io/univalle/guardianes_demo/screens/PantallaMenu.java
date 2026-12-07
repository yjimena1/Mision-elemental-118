package io.univalle.guardianes_demo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import io.univalle.guardianes_demo.Main;
import io.univalle.guardianes_demo.animations.AnimacionZorro;
import io.univalle.guardianes_demo.entities.DibujoAtomo;
import io.univalle.guardianes_demo.entities.Robi;
import io.univalle.guardianes_demo.progress.ProgresoJugador;
import io.univalle.guardianes_demo.ui.Boton;
import io.univalle.guardianes_demo.ui.Estilo;

/** Menú principal: JUGAR, MUNDOS, TABLA PERIÓDICA, LABORATORIO, MI PROGRESO, CONFIGURACIÓN y SALIR. */
public final class PantallaMenu extends PantallaBase {
    private final Boton[] botones;
    private final AnimacionZorro zorro;
    private final int[] capasCarbono = {2, 4};
    private final Color chip = new Color(0.05f, 0.10f, 0.20f, 0.85f);

    public PantallaMenu(Main juego) {
        super(juego);
        zorro = new AnimacionZorro(rec);
        String[] textos = {"JUGAR", "MUNDOS", "TABLA PERIÓDICA", "LABORATORIO", "MI PROGRESO", "CONFIGURACIÓN", "SALIR"};
        Color[] colores = {Estilo.VERDE, Estilo.AZUL, Estilo.MORADO, Estilo.CIAN.cpy().mul(0.7f, 0.8f, 0.8f, 1f),
            Estilo.NARANJA, Estilo.GRIS, Estilo.ROJO};
        botones = new Boton[textos.length];
        for (int i = 0; i < textos.length; i++) {
            botones[i] = new Boton(1130, 776 - i * 102, 680, 84, textos[i], colores[i]);
        }
    }

    @Override
    public void show() {
        super.show();
        juego.gestos.desactivar();
    }

    @Override
    protected void actualizar(float dt) { zorro.actualizar(dt); }

    @Override
    protected void dibujar() {
        dibujarFondoLaboratorio(0.45f);

        // Logotipo
        rec.batch.draw(rec.logo, 90, 100, 180, 230);
        // Título
        rec.texto(rec.fL, "MISIÓN ELEMENTAL", 90, 1010, Estilo.BLANCO);
        rec.texto(rec.fXL, "118", 90, 940, Estilo.DORADO);
        rec.texto(rec.fM, "APRENDER JUGANDO", 420, 880, Estilo.CIAN);
        rec.texto(rec.fS, "Explora  •  Descubre  •  Construye  •  Domina", 94, 800, Estilo.TEXTO_SUAVE);
        rec.texto(rec.fM, "Materia: Quimica", 700, 300, Estilo.CIAN);

        rec.texto(rec.fS, "Para 4to • 5to • 6to de sec ", 650, 250, Estilo.TEXTO_SUAVE);
        rec.texto(rec.fS, "Temas ", 700, 200, Estilo.TEXTO_SUAVE);
        rec.texto(rec.fS, "Tabla periodica ", 650, 170, Estilo.TEXTO_SUAVE);
        rec.texto(rec.fS, "Nomenclatura", 650, 140, Estilo.TEXTO_SUAVE);


        // Escenario decorativo
        DibujoAtomo.dibujar(rec, 800, 560, 6, 6, capasCarbono, tiempo, 60f, 200f);
        Robi.dibujar(rec, 300, 560, 170f, tiempo, false);
        rec.circulo(520, 150, 190, Estilo.SOMBRA);
        zorro.dibujar(520, 140, 420f, true);
        // Estado del jugador
        ProgresoJugador p = juego.progreso;
        rec.panel(1130, 940, 680, 90, chip);
        rec.restaurarColor();
        rec.texto(rec.fS, "Nivel " + p.nivel(), 1160, 1002, Estilo.DORADO);
        rec.texto(rec.fS, "★ " + p.totalEstrellas() + "/6", 1330, 1002, Estilo.DORADO);
        rec.texto(rec.fS, "● " + p.monedas(), 1500, 1002, Estilo.NARANJA);
        rec.rect(1160, 954, 620, 14, Estilo.GRIS);
        rec.rect(1160, 954, 620f * p.experienciaEnNivel() / ProgresoJugador.XP_POR_NIVEL, 14, Estilo.VERDE);
        rec.restaurarColor();
        for (Boton b : botones) b.dibujar(rec, b == botonPresionado);
    }

    @Override
    protected void alTocar(float x, float y, int puntero) {
        botonPresionado = null;
        for (Boton b : botones) if (b.contiene(x, y)) botonPresionado = b;
        if (botonPresionado != null) sonido("toque");
    }

    @Override
    protected void alSoltar(float x, float y, int puntero) {
        Boton b = botonPresionado;
        if (b == null || !b.contiene(x, y)) return;
        if (b == botones[0]) {
            if (!juego.progreso.misionCompletada(ProgresoJugador.MISION_MUNDO_1)) juego.irA(new PantallaMundoLaboratorio(juego));
            else if (!juego.progreso.misionCompletada(ProgresoJugador.MISION_MUNDO_2)) juego.irA(new PantallaMundoAtomico(juego));
            else juego.irA(new PantallaMundos(juego));
        } else if (b == botones[1]) juego.irA(new PantallaMundos(juego));
        else if (b == botones[2]) juego.irA(new PantallaTabla(juego));
        else if (b == botones[3]) juego.irA(new PantallaLaboratorio(juego));
        else if (b == botones[4]) juego.irA(new PantallaProgreso(juego));
        else if (b == botones[5]) juego.irA(new PantallaConfiguracion(juego));
        else Gdx.app.exit();
    }

    @Override
    protected void alAtras() { Gdx.app.exit(); }
}

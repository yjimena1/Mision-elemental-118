package io.univalle.guardianes_demo.screens;

import io.univalle.guardianes_demo.Main;
import io.univalle.guardianes_demo.input.ControlManos;
import io.univalle.guardianes_demo.input.GestureInput;
import io.univalle.guardianes_demo.ui.Boton;
import io.univalle.guardianes_demo.ui.Deslizador;
import io.univalle.guardianes_demo.ui.Estilo;

/** Volumen de música y efectos, control por cámara (opcional, con prueba en vivo) y reinicio del progreso. */
public final class PantallaConfiguracion extends PantallaBase {
    private final Boton volver, botonCamara, botonProbar, botonReiniciar;
    private final Deslizador musica, efectos;
    private boolean confirmarReinicio;
    private float tiempoConfirmacion;
    private boolean probando;

    public PantallaConfiguracion(Main juego) {
        super(juego);
        volver = crearBotonVolver();
        musica = new Deslizador(560, 800, 760, 0, 100, Math.round(juego.progreso.volumenMusica() * 100));
        efectos = new Deslizador(560, 690, 760, 0, 100, Math.round(juego.progreso.volumenEfectos() * 100));
        botonCamara = new Boton(560, 540, 520, 84, "", Estilo.AZUL);
        botonProbar = new Boton(1120, 540, 400, 84, "PROBAR CÁMARA", Estilo.MORADO);
        botonReiniciar = new Boton(560, 150, 620, 84, "REINICIAR PROGRESO", Estilo.ROJO);
    }

    @Override
    public void hide() {
        juego.gestos.desactivar();
        juego.progreso.guardarVolumenes(musica.valor() / 100f, efectos.valor() / 100f);
    }

    @Override
    protected void actualizar(float dt) {
        juego.audio.establecerVolumenes(musica.valor() / 100f, efectos.valor() / 100f);
        if (confirmarReinicio) {
            tiempoConfirmacion -= dt;
            if (tiempoConfirmacion <= 0f) confirmarReinicio = false;
        }
    }

    @Override
    protected void dibujar() {
        dibujarFondoLaboratorio(0.75f);
        dibujarTitulo("CONFIGURACIÓN");
        volver.dibujar(rec, volver == botonPresionado);
        rec.panel(120, 120, 1680, 800, Estilo.PANEL);
        rec.restaurarColor();
        rec.texto(rec.fM, "Música", 170, 850, Estilo.BLANCO);
        rec.textoDerecha(rec.fM, musica.valor() + " %", 1700, 850, Estilo.DORADO);
        musica.dibujar(rec, Estilo.CIAN);
        rec.texto(rec.fM, "Efectos", 170, 740, Estilo.BLANCO);
        rec.textoDerecha(rec.fM, efectos.valor() + " %", 1700, 740, Estilo.DORADO);
        efectos.dibujar(rec, Estilo.VERDE);

        rec.texto(rec.fM, "Cámara", 170, 590, Estilo.BLANCO);
        botonCamara.texto = juego.progreso.usarCamara() ? "CONTROL POR CÁMARA: SÍ" : "CONTROL POR CÁMARA: NO";
        botonCamara.color = juego.progreso.usarCamara() ? Estilo.VERDE : Estilo.GRIS;
        botonCamara.dibujar(rec, botonCamara == botonPresionado, rec.fS);
        botonProbar.texto = probando ? "DETENER PRUEBA" : "PROBAR CÁMARA";
        botonProbar.dibujar(rec, botonProbar == botonPresionado, rec.fS);

        GestureInput g = juego.gestos;
        rec.texto(rec.fS, "Estado: " + g.mensajeEstado(), 170, 470, Estilo.TEXTO_SUAVE);
        if (probando) {
            ControlManos c = g.controlActual();
            String texto = !c.personaDetectada ? "No se ve a ninguna persona. Colócate frente a la cámara."
                    : !c.manosDetectadas ? "Se ve tu cuerpo, pero no tus manos."
                    : "Altura de manos: " + c.altura + "   Dirección: " + c.lateral;
            rec.texto(rec.fS, texto, 170, 420, Estilo.DORADO);
        }
        rec.textoEnvuelto(rec.fS, "La cámara es opcional: los botones táctiles funcionan siempre. El video no se guarda ni se envía a ningún sitio.",
                170, 360, 1480, Estilo.TEXTO_SUAVE);
        rec.texto(rec.fM, "Progreso", 170, 230, Estilo.BLANCO);
        botonReiniciar.texto = confirmarReinicio ? "TOCA OTRA VEZ PARA BORRAR" : "REINICIAR PROGRESO";
        botonReiniciar.dibujar(rec, botonReiniciar == botonPresionado, rec.fS);
    }

    @Override
    protected void alTocar(float x, float y, int puntero) {
        botonPresionado = null;
        if (musica.toque(x, y) || efectos.toque(x, y)) return;
        Boton[] todos = {volver, botonCamara, botonProbar, botonReiniciar};
        for (Boton b : todos) if (b.contiene(x, y)) botonPresionado = b;
        if (botonPresionado != null) sonido("toque");
    }

    @Override
    protected void alArrastrar(float x, float y, int puntero) {
        musica.arrastre(x);
        efectos.arrastre(x);
    }

    @Override
    protected void alSoltar(float x, float y, int puntero) {
        musica.soltar();
        efectos.soltar();
        Boton b = botonPresionado;
        if (b == null || !b.contiene(x, y)) return;
        if (b == volver) alAtras();
        else if (b == botonCamara) {
            juego.progreso.guardarUsarCamara(!juego.progreso.usarCamara());
        } else if (b == botonProbar) {
            probando = !probando;
            if (probando) juego.gestos.activar(); else juego.gestos.desactivar();
        } else if (b == botonReiniciar) {
            if (confirmarReinicio) {
                juego.progreso.reiniciar();
                confirmarReinicio = false;
                sonido("error");
            } else {
                confirmarReinicio = true;
                tiempoConfirmacion = 4f;
            }
        }
    }

    @Override
    protected void alAtras() {
        juego.progreso.guardarVolumenes(musica.valor() / 100f, efectos.valor() / 100f);
        juego.irA(new PantallaMenu(juego));
    }
}

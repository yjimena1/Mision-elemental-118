package io.univalle.guardianes_demo.screens;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Align;
import io.univalle.guardianes_demo.Main;
import io.univalle.guardianes_demo.animations.AnimacionZorro;
import io.univalle.guardianes_demo.entities.Robi;
import io.univalle.guardianes_demo.missions.ContenidoMision;
import io.univalle.guardianes_demo.missions.Dialogo;
import io.univalle.guardianes_demo.missions.EtapaMision;
import io.univalle.guardianes_demo.missions.FlujoMision;
import io.univalle.guardianes_demo.missions.PaginaEducativa;
import io.univalle.guardianes_demo.missions.Pregunta;
import io.univalle.guardianes_demo.missions.SistemaEstrellas;
import io.univalle.guardianes_demo.ui.Boton;
import io.univalle.guardianes_demo.ui.Estilo;
import io.univalle.guardianes_demo.ui.TecladoNumerico;

/**
 * Pantalla base de una misión con las cinco etapas: introducción, experimentación, resolución (teclado numérico propio),
 * explicación educativa y evaluación. Las subclases implementan solo la etapa de experimentación.
 */
public abstract class PantallaMision extends PantallaBase {
    protected final FlujoMision flujo;
    protected final ContenidoMision contenido;

    private final Boton botonSalir, botonContinuar, botonAnterior, botonSiguiente, botonMundos, botonRepetir, botonProxima;
    private final Boton[] opciones = new Boton[4];
    private final TecladoNumerico teclado = new TecladoNumerico(1330, 150, 440, 540, 3);
    private final AnimacionZorro zorroIntro;
    private final Color chip = new Color();

    private EtapaMision etapaVista;
    private float caracteres;
    private int dialogoVisto = -1;
    private String retro = "";
    private boolean retroOk;
    private int teclaPulsada = TecladoNumerico.NINGUNA;
    private float avisoSalida;
    private boolean confirmarSalida;
    private int estrellasFinales, xpGanada, monedasGanadas;
    private float tiempoFinal;

    protected PantallaMision(Main juego, ContenidoMision contenido) {
        super(juego);
        this.contenido = contenido;
        this.flujo = new FlujoMision(contenido);
        zorroIntro = new AnimacionZorro(rec);
        botonSalir = new Boton(24, 996, 150, 64, "SALIR", Estilo.ROJO);
        botonContinuar = new Boton(140, 150, 520, 80, "CONTINUAR", Estilo.VERDE);
        botonAnterior = new Boton(140, 30, 340, 80, "◀ ANTERIOR", Estilo.GRIS);
        botonSiguiente = new Boton(1440, 30, 340, 80, "SIGUIENTE ▶", Estilo.VERDE);
        botonMundos = new Boton(160, 130, 480, 90, "VOLVER A MUNDOS", Estilo.AZUL);
        botonRepetir = new Boton(720, 130, 480, 90, "REPETIR", Estilo.NARANJA);
        botonProxima = new Boton(1280, 130, 480, 90, "SIGUIENTE MUNDO ▶", Estilo.VERDE);
        for (int i = 0; i < 4; i++) opciones[i] = new Boton(160, 590 - i * 110, 1080, 92, "", Estilo.AZUL);
    }

    // ---------------- Ganchos para las subclases ----------------
    protected abstract void iniciarExperimentacion();

    protected abstract void actualizarExperimentacion(float dt);

    protected abstract void dibujarExperimentacion();

    protected void tocarExperimentacion(float x, float y, int puntero) { }

    protected void arrastrarExperimentacion(float x, float y, int puntero) { }

    protected void soltarExperimentacion(float x, float y, int puntero) { }

    protected boolean teclaExperimentacion(int tecla) { return false; }

    /** Pantalla a la que lleva el botón SIGUIENTE MUNDO al terminar; null si no hay. */
    protected abstract PantallaBase siguientePantalla();

    protected abstract PantallaBase reiniciarMision();

    /** true si la experimentación puede usar la cámara (se activa solo si el estudiante la habilitó en Configuración). */
    protected boolean usaCamara() { return false; }

    protected final void terminarExperimentacion() {
        flujo.completarExperimentacion();
    }

    // ---------------- Ciclo de vida ----------------
    @Override
    public void show() {
        super.show();
        activarCamaraSiCorresponde();
    }

    @Override
    public void resume() { activarCamaraSiCorresponde(); }

    private void activarCamaraSiCorresponde() {
        if (usaCamara() && juego.progreso.usarCamara() && flujo.etapa() == EtapaMision.EXPERIMENTACION) juego.gestos.activar();
    }

    @Override
    public void pause() { juego.gestos.desactivar(); }

    @Override
    public void hide() { juego.gestos.desactivar(); }

    // ---------------- Actualización ----------------
    @Override
    protected void actualizar(float dt) {
        EtapaMision etapa = flujo.etapa();
        if (etapa != etapaVista) alCambiarEtapa(etapa);
        zorroIntro.actualizar(dt);
        if (avisoSalida > 0f) {
            avisoSalida -= dt;
            if (avisoSalida <= 0f) confirmarSalida = false;
        }
        switch (etapa) {
            case INTRODUCCION:
                if (flujo.indiceDialogo() != dialogoVisto) {
                    dialogoVisto = flujo.indiceDialogo();
                    caracteres = 0f;
                }
                caracteres += 55f * dt;
                break;
            case EXPERIMENTACION:
                actualizarExperimentacion(dt);
                break;
            case COMPLETADA:
                tiempoFinal += dt;
                break;
            default:
                break;
        }
    }

    private void alCambiarEtapa(EtapaMision etapa) {
        etapaVista = etapa;
        retro = "";
        teclado.limpiar();
        switch (etapa) {
            case EXPERIMENTACION:
                iniciarExperimentacion();
                activarCamaraSiCorresponde();
                break;
            case RESOLUCION:
            case EVALUACION:
                juego.gestos.desactivar();
                prepararPregunta();
                break;
            case COMPLETADA:
                estrellasFinales = flujo.estrellas();
                xpGanada = SistemaEstrellas.experiencia(estrellasFinales);
                monedasGanadas = SistemaEstrellas.monedas(flujo.aciertos(), estrellasFinales);
                juego.progreso.completarMision(contenido.id(), estrellasFinales);
                juego.progreso.sumarExperiencia(xpGanada);
                juego.progreso.sumarMonedas(monedasGanadas);
                juego.progreso.registrarEvaluacion();
                zorroIntro.establecer(AnimacionZorro.Estado.CELEBRAR);
                juego.particulas.celebracion(960, 400, 120);
                sonido("victoria");
                break;
            default:
                break;
        }
    }

    private void prepararPregunta() {
        retro = "";
        teclado.limpiar();
        Pregunta p = flujo.preguntaActual();
        for (int i = 0; i < 4; i++) {
            opciones[i].color = Estilo.AZUL;
            opciones[i].habilitado = !p.numerica && i < p.opciones.length;
            opciones[i].texto = !p.numerica && i < p.opciones.length ? p.opciones[i] : "";
        }
    }

    // ---------------- Dibujo ----------------
    @Override
    protected void dibujar() {
        EtapaMision etapa = flujo.etapa();
        if (etapa == EtapaMision.EXPERIMENTACION) {
            dibujarExperimentacion();
        } else {
            dibujarFondoLaboratorio(0.82f);
        }
        dibujarBarraEtapas();
        botonSalir.dibujar(rec, botonSalir == botonPresionado, rec.fS);
        switch (etapa) {
            case INTRODUCCION: dibujarIntroduccion(); break;
            case RESOLUCION: dibujarResolucion(); break;
            case EXPLICACION: dibujarExplicacion(); break;
            case EVALUACION: dibujarEvaluacion(); break;
            case COMPLETADA: dibujarFinal(); break;
            default: break;
        }
        if (confirmarSalida) {
            rec.panel(560, 950, 800, 56, Estilo.PANEL_CLARO);
            rec.restaurarColor();
            rec.textoCentrado(rec.fS, "Toca SALIR otra vez para abandonar la misión", 960, 978, Estilo.NARANJA);
        }
    }

    private void dibujarBarraEtapas() {
        EtapaMision[] etapas = EtapaMision.values();
        EtapaMision actual = flujo.etapa();
        for (int i = 0; i < 5; i++) {
            boolean hecha = actual.ordinal() > i, activa = actual.ordinal() == i;
            chip.set(hecha ? Estilo.VERDE : activa ? Estilo.AZUL : Estilo.GRIS);
            float x = 200 + i * 300;
            rec.panel(x, 1000, 290, 56, chip);
            rec.restaurarColor();
            rec.textoCentrado(rec.fS, etapas[i].titulo(), x + 145, 1028, hecha || activa ? Estilo.BLANCO : Estilo.TEXTO_SUAVE);
        }
    }

    private void dibujarIntroduccion() {
        rec.textoEnvuelto(rec.fL, contenido.titulo(), 160, 930, 1600, Estilo.DORADO, Align.center);
        zorroIntro.dibujar(1560, 380, 340f, false);
        Dialogo d = flujo.dialogoActual();
        rec.panel(120, 70, 1680, 320, Estilo.PANEL);
        rec.restaurarColor();
        boolean escribiendo = caracteres < d.texto.length();
        Robi.dibujar(rec, 270, 330, 190f, tiempo, escribiendo);
        rec.texto(rec.fM, d.personaje, 420, 360, Estilo.DORADO);
        rec.textoParcial(rec.fM, d.texto, (int) caracteres, 420, 300, 1300, Estilo.BLANCO);
        if (!escribiendo && MathUtils.sin(tiempo * 6f) > -0.3f) {
            rec.textoDerecha(rec.fS, "Toca para continuar ▶   " + (flujo.indiceDialogo() + 1) + "/" + flujo.totalDialogos(), 1760, 130, Estilo.CIAN);
        }
    }

    private void dibujarResolucion() {
        Pregunta p = flujo.preguntaActual();
        rec.panel(80, 120, 1210, 810, Estilo.PANEL);
        rec.restaurarColor();
        rec.texto(rec.fM, "RESOLUCIÓN  ·  " + (flujo.indicePregunta() + 1) + " de " + flujo.totalPreguntas(), 120, 900, Estilo.DORADO);
        rec.textoEnvuelto(rec.fM, p.enunciado, 120, 820, 1130, Estilo.BLANCO);
        rec.panel(1330, 720, 440, 120, Estilo.PANEL);
        rec.restaurarColor();
        rec.textoCentrado(rec.fXL, teclado.vacio() ? "_" : teclado.texto(), 1550, 780, Estilo.CIAN);
        teclado.dibujar(rec, teclaPulsada);
        dibujarRetro(120, 560, 1130);
        if (flujo.preguntaRespondida()) botonContinuar.dibujar(rec, botonContinuar == botonPresionado);
        else rec.texto(rec.fS, "Escribe tu respuesta con el teclado y pulsa OK.", 120, 230, Estilo.TEXTO_SUAVE);
        dibujarRobiPequeno();
    }

    private void dibujarRobiPequeno() {
        Robi.dibujar(rec, 1140, 220, 120f, tiempo, false);
    }

    private void dibujarRetro(float x, float yArriba, float ancho) {
        if (retro.isEmpty()) return;
        rec.textoEnvuelto(rec.fM, retro, x, yArriba, ancho, retroOk ? Estilo.VERDE_CLARO : Estilo.NARANJA);
    }

    private void dibujarEvaluacion() {
        Pregunta p = flujo.preguntaActual();
        rec.panel(80, 120, 1760, 810, Estilo.PANEL);
        rec.restaurarColor();
        rec.texto(rec.fM, "EVALUACIÓN  ·  " + (flujo.indicePregunta() + 1) + " de " + flujo.totalPreguntas(), 120, 900, Estilo.DORADO);
        rec.textoEnvuelto(rec.fM, p.enunciado, 120, 830, 1680, Estilo.BLANCO);
        for (int i = 0; i < 4; i++) {
            if (!opciones[i].texto.isEmpty()) opciones[i].dibujar(rec, opciones[i] == botonPresionado, rec.fS);
        }
        dibujarRetro(1290, 600, 520);
        if (flujo.preguntaRespondida()) {
            botonContinuar.area.set(1290, 150, 520, 80);
            botonContinuar.dibujar(rec, botonContinuar == botonPresionado);
        }
    }

    private void dibujarExplicacion() {
        PaginaEducativa pagina = flujo.paginaActual();
        rec.panel(100, 130, 1720, 800, Estilo.PANEL);
        rec.restaurarColor();
        rec.textoEnvuelto(rec.fS, "EXPLICACIÓN  ·  " + pagina.etiqueta, 140, 905, 1600, Estilo.CIAN);
        rec.texto(rec.fL, pagina.titulo, 140, 850, Estilo.DORADO);
        float y = 760;
        for (String linea : pagina.lineas) {
            rec.circulo(158, y - 20, 8, Estilo.CIAN);
            float h = rec.textoEnvuelto(rec.fM, linea, 190, y, 1580, Estilo.BLANCO);
            y -= Math.max(h, 40f) + 26f;
        }
        for (int i = 0; i < flujo.totalPaginas(); i++) {
            rec.circulo(960 - (flujo.totalPaginas() - 1) * 20 + i * 40, 70, i == flujo.indicePagina() ? 10 : 6,
                    i == flujo.indicePagina() ? Estilo.DORADO : Estilo.GRIS);
        }
        rec.restaurarColor();
        if (flujo.indicePagina() > 0) botonAnterior.dibujar(rec, botonAnterior == botonPresionado);
        botonSiguiente.texto = flujo.indicePagina() == flujo.totalPaginas() - 1 ? "A EVALUARME ▶" : "SIGUIENTE ▶";
        botonSiguiente.dibujar(rec, botonSiguiente == botonPresionado);
        rec.restaurarColor();
        Robi.dibujar(rec, 1700, 230, 110f, tiempo, false);
    }

    private void dibujarFinal() {
        dibujarFondoLaboratorio(0.0f);
        rec.rect(0, 0, Estilo.ANCHO, Estilo.ALTO, Estilo.VELO);
        rec.restaurarColor();
        rec.panel(260, 110, 1400, 820, Estilo.PANEL);
        rec.restaurarColor();
        rec.textoCentrado(rec.fL, "¡MISIÓN COMPLETADA!", 960, 860, Estilo.DORADO);
        for (int i = 0; i < 3; i++) {
            float aparece = MathUtils.clamp((tiempoFinal - 0.3f * i) * 3f, 0f, 1f);
            boolean ganada = i < estrellasFinales;
            float escala = 1f + (1f - aparece) * 0.8f;
            if (aparece > 0f) {
                rec.circulo(960 - 200 + i * 200, 680, 78 * escala, ganada ? Estilo.DORADO : Estilo.GRIS, 0.25f * aparece);
                rec.textoCentrado(rec.fXL, "★", 960 - 200 + i * 200, 680, ganada ? Estilo.DORADO : Estilo.GRIS);
            }
        }
        rec.restaurarColor();
        rec.textoCentrado(rec.fM, contenido.titulo(), 960, 540, Estilo.BLANCO);
        rec.textoCentrado(rec.fM, "Errores: " + flujo.errores() + "     Aciertos: " + flujo.aciertos(), 960, 440, Estilo.TEXTO_SUAVE);
        rec.textoCentrado(rec.fM, "+" + xpGanada + " XP     +" + monedasGanadas + " monedas", 960, 360, Estilo.NARANJA);
        zorroIntro.dibujar(430, 130, 300f, true);
        botonMundos.dibujar(rec, botonMundos == botonPresionado, rec.fS);
        botonRepetir.dibujar(rec, botonRepetir == botonPresionado, rec.fS);
        if (haySiguiente()) botonProxima.dibujar(rec, botonProxima == botonPresionado, rec.fS);
    }

    private boolean haySiguiente() { return !contenido.id().equals("mundo4"); }

    // ---------------- Entrada ----------------
    @Override
    protected void alTocar(float x, float y, int puntero) {
        botonPresionado = null;
        if (botonSalir.contiene(x, y)) {
            botonPresionado = botonSalir;
            sonido("toque");
            return;
        }
        switch (flujo.etapa()) {
            case INTRODUCCION:
                Dialogo d = flujo.dialogoActual();
                if (caracteres < d.texto.length()) caracteres = d.texto.length();
                else {
                    flujo.avanzarDialogo();
                    sonido("toque");
                }
                break;
            case EXPERIMENTACION:
                tocarExperimentacion(x, y, puntero);
                break;
            case RESOLUCION:
            case EVALUACION:
                tocarPregunta(x, y);
                break;
            case EXPLICACION:
                if (flujo.indicePagina() > 0 && botonAnterior.contiene(x, y)) botonPresionado = botonAnterior;
                if (botonSiguiente.contiene(x, y)) botonPresionado = botonSiguiente;
                break;
            case COMPLETADA:
                if (botonMundos.contiene(x, y)) botonPresionado = botonMundos;
                if (botonRepetir.contiene(x, y)) botonPresionado = botonRepetir;
                if (haySiguiente() && botonProxima.contiene(x, y)) botonPresionado = botonProxima;
                break;
            default:
                break;
        }
        if (botonPresionado != null) sonido("toque");
    }

    private void tocarPregunta(float x, float y) {
        Pregunta p = flujo.preguntaActual();
        if (flujo.preguntaRespondida()) {
            if (botonContinuar.contiene(x, y)) botonPresionado = botonContinuar;
            return;
        }
        if (p.numerica) {
            teclaPulsada = teclado.toque(x, y);
            if (teclaPulsada == TecladoNumerico.ACEPTAR) responderNumerica();
            if (teclaPulsada != TecladoNumerico.NINGUNA) sonido("toque");
        } else {
            for (int i = 0; i < p.opciones.length; i++) if (opciones[i].contiene(x, y)) elegirOpcion(i);
        }
    }

    private void responderNumerica() {
        if (teclado.vacio()) return;
        Pregunta p = flujo.preguntaActual();
        int valor = teclado.valor();
        if (flujo.responder(valor)) {
            retroOk = true;
            retro = "¡Correcto! " + p.explicacion;
            sonido("acierto");
            juego.particulas.explosion(1550, 780, 24, Estilo.VERDE, 380f, 10f);
        } else {
            retroOk = false;
            retro = p.retroalimentacionError(valor);
            teclado.limpiar();
            sonido("error");
        }
    }

    private void elegirOpcion(int i) {
        Pregunta p = flujo.preguntaActual();
        if (flujo.responder(i)) {
            retroOk = true;
            opciones[i].color = Estilo.VERDE;
            retro = "¡Correcto! " + p.explicacion;
            sonido("acierto");
            juego.particulas.explosion(opciones[i].area.x + opciones[i].area.width / 2f, opciones[i].area.y + 46, 24, Estilo.VERDE, 380f, 10f);
        } else {
            retroOk = false;
            opciones[i].color = Estilo.ROJO;
            retro = p.retroalimentacionError(i);
            sonido("error");
        }
    }

    @Override
    protected void alArrastrar(float x, float y, int puntero) {
        if (flujo.etapa() == EtapaMision.EXPERIMENTACION) arrastrarExperimentacion(x, y, puntero);
    }

    @Override
    protected void alSoltar(float x, float y, int puntero) {
        teclaPulsada = TecladoNumerico.NINGUNA;
        if (flujo.etapa() == EtapaMision.EXPERIMENTACION) soltarExperimentacion(x, y, puntero);
        Boton b = botonPresionado;
        if (b == null || !b.contiene(x, y)) return;
        if (b == botonSalir) {
            if (confirmarSalida) juego.irA(new PantallaMundos(juego));
            else {
                confirmarSalida = true;
                avisoSalida = 3f;
            }
        } else if (b == botonContinuar) {
            flujo.continuarDespuesDeAcertar();
            retro = "";
            if (flujo.enPreguntas()) prepararPregunta();
        } else if (b == botonAnterior) flujo.paginaAnterior();
        else if (b == botonSiguiente) flujo.paginaSiguiente();
        else if (b == botonMundos) juego.irA(new PantallaMundos(juego));
        else if (b == botonRepetir) juego.irA(reiniciarMision());
        else if (b == botonProxima) {
            PantallaBase siguiente = siguientePantalla();
            juego.irA(siguiente != null ? siguiente : new PantallaMundos(juego));
        }
    }

    @Override
    protected boolean alTeclaAbajo(int tecla) {
        EtapaMision etapa = flujo.etapa();
        if (etapa == EtapaMision.EXPERIMENTACION) return teclaExperimentacion(tecla);
        if (etapa == EtapaMision.INTRODUCCION && (tecla == Input.Keys.SPACE || tecla == Input.Keys.ENTER)) {
            alTocar(-1, -1, 0);
            return true;
        }
        if (etapa == EtapaMision.RESOLUCION && !flujo.preguntaRespondida()) {
            if (tecla >= Input.Keys.NUM_0 && tecla <= Input.Keys.NUM_9) teclado.escribirDigito(tecla - Input.Keys.NUM_0);
            else if (tecla >= Input.Keys.NUMPAD_0 && tecla <= Input.Keys.NUMPAD_9) teclado.escribirDigito(tecla - Input.Keys.NUMPAD_0);
            else if (tecla == Input.Keys.BACKSPACE) teclado.borrar();
            else if (tecla == Input.Keys.ENTER) responderNumerica();
            else return false;
            return true;
        }
        return false;
    }

    @Override
    protected void alAtras() {
        if (confirmarSalida) juego.irA(new PantallaMundos(juego));
        else {
            confirmarSalida = true;
            avisoSalida = 3f;
        }
    }
}

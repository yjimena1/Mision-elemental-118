package io.univalle.guardianes_demo;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.univalle.guardianes_demo.audio.GestorAudio;
import io.univalle.guardianes_demo.chemistry.CatalogoElementos;
import io.univalle.guardianes_demo.input.GestureInput;
import io.univalle.guardianes_demo.input.GestureInputNulo;
import io.univalle.guardianes_demo.progress.ProgresoJugador;
import io.univalle.guardianes_demo.screens.PantallaMenu;
import io.univalle.guardianes_demo.ui.Estilo;
import io.univalle.guardianes_demo.ui.Particulas;
import io.univalle.guardianes_demo.ui.Recursos;

/**
 * MISIÓN ELEMENTAL 118: APRENDER JUGANDO.
 * Punto de entrada común (escritorio y Android). Conserva los recursos compartidos, el progreso,
 * el audio, la entrada corporal opcional y las transiciones entre pantallas.
 */
public class Main extends Game {
    public static final String PREFERENCIAS = "mision_elemental_118";

    public Recursos rec;
    public CatalogoElementos catalogo;
    public ProgresoJugador progreso;
    public GestorAudio audio;
    public Particulas particulas;
    public OrthographicCamera camara;
    public FitViewport viewport;
    public final GestureInput gestos;

    private Screen pendiente;
    private float fundido;
    private int fase; // 0 = sin transición, 1 = oscureciendo, 2 = aclarando
    private final Color colorFundido = new Color(0.02f, 0.04f, 0.10f, 0f);

    /** Escritorio: sin cámara. */
    public Main() { this(new GestureInputNulo()); }

    /** Android: recibe la implementación de entrada corporal (CameraX + ML Kit). */
    public Main(GestureInput gestos) { this.gestos = gestos; }

    @Override
    public void create() {
        camara = new OrthographicCamera();
        viewport = new FitViewport(Estilo.ANCHO, Estilo.ALTO, camara);
        camara.position.set(Estilo.ANCHO / 2f, Estilo.ALTO / 2f, 0f);
        rec = new Recursos();
        catalogo = CatalogoElementos.cargar(Gdx.files.internal(CatalogoElementos.RUTA));
        progreso = new ProgresoJugador(Gdx.app.getPreferences(PREFERENCIAS));
        audio = new GestorAudio(progreso.volumenMusica(), progreso.volumenEfectos());
        particulas = new Particulas();
        audio.iniciarMusica();
        setScreen(new PantallaMenu(this));
    }

    /** Cambia de pantalla con un fundido. */
    public void irA(Screen nueva) {
        if (fase != 0) return;
        pendiente = nueva;
        fase = 1;
    }

    public boolean enTransicion() { return fase != 0; }

    @Override
    public void render() {
        float dt = Math.min(Gdx.graphics.getDeltaTime(), 0.05f);
        if (fase == 1) {
            fundido += dt / 0.22f;
            if (fundido >= 1f) {
                fundido = 1f;
                Screen anterior = getScreen();
                setScreen(pendiente);
                pendiente = null;
                if (anterior != null) anterior.dispose();
                fase = 2;
            }
        } else if (fase == 2) {
            fundido -= dt / 0.22f;
            if (fundido <= 0f) {
                fundido = 0f;
                fase = 0;
            }
        }
        super.render();
        if (fundido > 0f) {
            camara.update();
            rec.batch.setProjectionMatrix(camara.combined);
            rec.batch.begin();
            colorFundido.a = fundido;
            rec.rect(0, 0, Estilo.ANCHO, Estilo.ALTO, colorFundido);
            rec.restaurarColor();
            rec.batch.end();
        }
    }

    @Override
    public void resize(int ancho, int alto) {
        viewport.update(ancho, alto, true);
        super.resize(ancho, alto);
    }

    @Override
    public void pause() {
        gestos.desactivar();
        audio.pausarMusica();
        super.pause();
    }

    @Override
    public void resume() {
        audio.iniciarMusica();
        super.resume();
    }

    @Override
    public void dispose() {
        super.dispose();
        gestos.desactivar();
        audio.dispose();
        rec.dispose();
    }
}

package io.univalle.guardianes_demo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import io.univalle.guardianes_demo.Main;
import io.univalle.guardianes_demo.ui.Boton;
import io.univalle.guardianes_demo.ui.Estilo;
import io.univalle.guardianes_demo.ui.Recursos;

/** Base de todas las pantallas: ciclo render, conversión de coordenadas táctiles y utilidades comunes. */
public abstract class PantallaBase extends ScreenAdapter {
    protected final Main juego;
    protected final Recursos rec;
    protected float tiempo;
    protected Boton botonPresionado;
    protected final Vector2 punto = new Vector2();
    private final Vector2 toque = new Vector2();
    private final Color veloTmp = new Color();

    protected PantallaBase(Main juego) {
        this.juego = juego;
        this.rec = juego.rec;
    }

    private final InputAdapter adaptador = new InputAdapter() {
        @Override
        public boolean touchDown(int sx, int sy, int puntero, int boton) {
            if (juego.enTransicion()) return true;
            convertir(sx, sy);
            alTocar(toque.x, toque.y, puntero);
            return true;
        }

        @Override
        public boolean touchDragged(int sx, int sy, int puntero) {
            if (juego.enTransicion()) return true;
            convertir(sx, sy);
            alArrastrar(toque.x, toque.y, puntero);
            return true;
        }

        @Override
        public boolean touchUp(int sx, int sy, int puntero, int boton) {
            if (juego.enTransicion()) return true;
            convertir(sx, sy);
            alSoltar(toque.x, toque.y, puntero);
            botonPresionado = null;
            return true;
        }

        @Override
        public boolean keyDown(int tecla) {
            if (juego.enTransicion()) return true;
            if (tecla == Input.Keys.ESCAPE || tecla == Input.Keys.BACK) {
                alAtras();
                return true;
            }
            return alTeclaAbajo(tecla);
        }
    };

    private void convertir(int sx, int sy) {
        toque.set(sx, sy);
        juego.viewport.unproject(toque);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(adaptador);
        Gdx.input.setCatchKey(Input.Keys.BACK, true);
    }

    @Override
    public void render(float delta) {
        float dt = Math.min(delta, 0.05f);
        tiempo += dt;
        actualizar(dt);
        juego.particulas.actualizar(dt);
        ScreenUtils.clear(Estilo.FONDO.r, Estilo.FONDO.g, Estilo.FONDO.b, 1f);
        juego.viewport.apply();
        juego.camara.update();
        rec.batch.setProjectionMatrix(juego.camara.combined);
        rec.batch.begin();
        dibujar();
        juego.particulas.dibujar(rec);
        rec.restaurarColor();
        rec.batch.end();
    }

    @Override
    public void resize(int ancho, int alto) { juego.viewport.update(ancho, alto, true); }

    // ---- Ganchos que implementan las pantallas ----
    protected abstract void actualizar(float dt);

    protected abstract void dibujar();

    protected void alTocar(float x, float y, int puntero) { }

    protected void alArrastrar(float x, float y, int puntero) { }

    protected void alSoltar(float x, float y, int puntero) { }

    protected void alAtras() { }

    protected boolean alTeclaAbajo(int tecla) { return false; }

    // ---- Utilidades ----
    /** true si algún dedo está actualmente dentro del rectángulo (para botones que se mantienen pulsados). */
    protected boolean mantenido(Rectangle zona) {
        for (int i = 0; i < 5; i++) {
            if (!Gdx.input.isTouched(i)) continue;
            punto.set(Gdx.input.getX(i), Gdx.input.getY(i));
            juego.viewport.unproject(punto);
            if (zona.contains(punto.x, punto.y)) return true;
        }
        return false;
    }

    protected void sonido(String nombre) { juego.audio.efecto(nombre); }

    /** Fondo del laboratorio con un velo oscuro de opacidad dada (0 = sin velo). */
    protected void dibujarFondoLaboratorio(float opacidadVelo) {
        rec.batch.setColor(Color.WHITE);
        rec.batch.draw(rec.fondoLaboratorio, 0, 0, Estilo.ANCHO, Estilo.ALTO);
        if (opacidadVelo > 0f) rec.rect(0, 0, Estilo.ANCHO, Estilo.ALTO, veloTmp.set(0.02f, 0.04f, 0.10f, opacidadVelo));
        rec.restaurarColor();
    }

    protected void dibujarTitulo(String titulo) {
        rec.panel(0, Estilo.ALTO - 120, Estilo.ANCHO, 120, Estilo.PANEL);
        rec.restaurarColor();
        rec.textoCentrado(rec.fL, titulo, Estilo.ANCHO / 2f, Estilo.ALTO - 60, Estilo.BLANCO);
    }

    /** Botón estándar "VOLVER" arriba a la izquierda. */
    protected Boton crearBotonVolver() {
        return new Boton(36, Estilo.ALTO - 100, 240, 80, "◀ VOLVER", Estilo.NARANJA);
    }
}

package io.univalle.guardianes_demo.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import io.univalle.guardianes_demo.Main;
import io.univalle.guardianes_demo.chemistry.Elemento;
import io.univalle.guardianes_demo.missions.ContenidoMundo4;
import io.univalle.guardianes_demo.ui.Estilo;

/**
 * MUNDO 4: FÁBRICA DE ELEMENTOS. Cada pedido pide un objeto; el estudiante elige el elemento cuyas propiedades encajan
 * y ve cómo la fábrica lo produce. Al equivocarse recibe las aplicaciones reales del elemento elegido (datos del catálogo).
 */
public final class PantallaMundoFabrica extends PantallaMision {
    private static final int PEDIDOS = ContenidoMundo4.PEDIDOS.length;
    private static final float DURACION = 1.5f;
    private static final float BANDA_Y = 560f;

    private final Rectangle[] fichas = new Rectangle[4];
    private final Color[] colorFicha = new Color[4];
    private final int[] opcionesZ = new int[4];
    private final boolean[] producido = new boolean[PEDIDOS];
    private int pedido;
    private boolean fabricando, fin;
    private float t, temporizador;
    private String mensaje = "Lee el pedido y elige el elemento adecuado.";
    private boolean mensajeOk = true;
    private final Color tmp = new Color();
    private final Color cobre = new Color(0.85f, 0.45f, 0.22f, 1f);
    private final Color acero = new Color(0.62f, 0.68f, 0.76f, 1f);
    private final Color verdeChip = new Color(0.10f, 0.45f, 0.30f, 1f);
    private final Color amarilloFoco = new Color(1f, 0.93f, 0.55f, 1f);
    private final Color rojoGlobo = new Color(0.93f, 0.25f, 0.30f, 1f);

    public PantallaMundoFabrica(Main juego) {
        super(juego, new ContenidoMundo4(juego.catalogo));
        for (int i = 0; i < 4; i++) {
            fichas[i] = new Rectangle(100 + i * 445, 250, 415, 210);
            colorFicha[i] = new Color();
        }
    }

    @Override protected PantallaBase siguientePantalla() { return null; }

    @Override protected PantallaBase reiniciarMision() { return new PantallaMundoFabrica(juego); }

    @Override protected void iniciarExperimentacion() { prepararOpciones(); }

    private void prepararOpciones() {
        int[] z = ContenidoMundo4.opcionesDe(pedido);
        for (int i = 0; i < 4; i++) {
            opcionesZ[i] = z[i];
            colorFicha[i].set(Estilo.PANEL_CLARO);
        }
        mensaje = "Lee el pedido y elige el elemento adecuado.";
        mensajeOk = true;
    }

    @Override
    protected void actualizarExperimentacion(float dt) {
        if (fabricando) {
            t += dt / DURACION;
            if (t >= 1f) {
                producido[pedido] = true;
                fabricando = false;
                pedido++;
                if (pedido >= PEDIDOS) {
                    fin = true;
                    temporizador = 1.8f;
                    pedido = PEDIDOS - 1;
                    juego.particulas.celebracion(960, 300, 90);
                    sonido("victoria");
                } else {
                    prepararOpciones();
                }
            }
        } else if (fin) {
            temporizador -= dt;
            if (temporizador <= 0f) terminarExperimentacion();
        }
    }

    // ---------------- Dibujo ----------------
    @Override
    protected void dibujarExperimentacion() {
        dibujarFondoLaboratorio(0.65f);
        ContenidoMundo4.Pedido p = ContenidoMundo4.PEDIDOS[pedido];
        // Pedido
        rec.panel(80, 660, 900, 250, Estilo.PANEL);
        rec.restaurarColor();
        rec.texto(rec.fS, "PEDIDO " + (pedido + 1) + " de " + PEDIDOS, 110, 890, Estilo.DORADO);
        rec.texto(rec.fL, p.objeto, 110, 850, Estilo.BLANCO);
        rec.textoEnvuelto(rec.fS, "Necesita: " + p.necesidad + ".", 110, 770, 560, Estilo.CIAN);
        dibujarObjeto(pedido, 830, 775, 1.3f);
        // Fábrica y banda
        float temblor = fabricando ? MathUtils.sin(tiempo * 50f) * 3f : 0f;
        rec.rect(80, BANDA_Y - 14, 1760, 22, Estilo.GRIS);
        for (int i = 0; i < 44; i++) rec.rect(90 + i * 40 + ((tiempo * 60f) % 40f), BANDA_Y - 12, 8, 18, Estilo.FONDO, 0.5f);
        rec.panel(140 + temblor, BANDA_Y + 8, 260, 130, Estilo.AZUL);
        rec.restaurarColor();
        rec.cuadradoGirado(190, BANDA_Y + 90, 36, tiempo * (fabricando ? 240f : 40f), Estilo.NARANJA);
        rec.cuadradoGirado(250, BANDA_Y + 70, 26, -tiempo * (fabricando ? 300f : 50f), Estilo.DORADO);
        rec.restaurarColor();
        rec.textoCentrado(rec.fS, "FÁBRICA", 270 + temblor, BANDA_Y + 30, Estilo.BLANCO);
        // Almacén
        rec.texto(rec.fS, "ALMACÉN", 1020, 770, Estilo.TEXTO_SUAVE);
        for (int i = 0; i < PEDIDOS; i++) {
            float x = 1060 + i * 150f;
            rec.panel(x - 60, BANDA_Y + 8, 120, 120, Estilo.PANEL);
            rec.restaurarColor();
            if (producido[i]) dibujarObjeto(i, x, BANDA_Y + 66, 0.55f);
        }
        if (fabricando) {
            float e = t * t * (3f - 2f * t);
            float xi = MathUtils.lerp(400f, 1060f + pedido * 150f, e);
            dibujarObjeto(pedido, xi, BANDA_Y + 66, MathUtils.lerp(0.3f, 0.55f, e));
        }
        // Elementos
        rec.texto(rec.fS, "Elige el elemento:", 100, 500, Estilo.TEXTO_SUAVE);
        for (int i = 0; i < 4; i++) dibujarFicha(i);
        rec.panel(100, 40, 1720, 170, Estilo.PANEL);
        rec.restaurarColor();
        rec.textoEnvuelto(rec.fS, mensaje, 130, 190, 1660, mensajeOk ? Estilo.TEXTO_SUAVE : Estilo.NARANJA);
        if (fin) {
            rec.panel(560, 440, 800, 140, Estilo.PANEL);
            rec.restaurarColor();
            rec.textoCentrado(rec.fL, "¡Pedidos completados!", 960, 510, Estilo.DORADO);
        }
    }

    private void dibujarFicha(int i) {
        Rectangle r = fichas[i];
        Elemento e = juego.catalogo.porZ(opcionesZ[i]);
        rec.panel(r.x, r.y - 6, r.width, r.height, Estilo.SOMBRA);
        rec.panel(r.x, r.y, r.width, r.height, colorFicha[i]);
        tmp.set(e.categoria.rgba());
        rec.panel(r.x + 16, r.y + 16, 110, 110, tmp);
        rec.restaurarColor();
        rec.textoCentrado(rec.fL, e.simbolo, r.x + 71, r.y + 71, Estilo.BLANCO);
        rec.texto(rec.fM, e.nombre, r.x + 142, r.y + 120, Estilo.BLANCO);
        rec.texto(rec.fS, "Z = " + e.numeroAtomico, r.x + 142, r.y + 70, Estilo.CIAN);
        rec.textoEnvuelto(rec.fS, e.categoria.etiqueta(), r.x + 16, r.y + 195, r.width - 32, Estilo.TEXTO_SUAVE);
    }

    /** Iconos de los objetos dibujados con formas simples. */
    private void dibujarObjeto(int tipo, float cx, float cy, float esc) {
        switch (tipo) {
            case 0: // cable
                for (int k = 0; k < 14; k++) {
                    float x1 = cx - 70 * esc + k * 10 * esc, x2 = x1 + 10 * esc;
                    rec.linea(x1, cy + MathUtils.sin(k * 0.9f) * 16 * esc, x2, cy + MathUtils.sin((k + 1) * 0.9f) * 16 * esc, 9 * esc, cobre);
                }
                rec.panel(cx - 92 * esc, cy - 14 * esc, 28 * esc, 28 * esc, acero);
                rec.panel(cx + 66 * esc, cy - 14 * esc, 28 * esc, 28 * esc, acero);
                break;
            case 1: // globo
                rec.linea(cx, cy - 20 * esc, cx + 12 * esc, cy - 60 * esc, 3 * esc, Estilo.TEXTO_SUAVE);
                rec.linea(cx + 12 * esc, cy - 60 * esc, cx - 4 * esc, cy - 95 * esc, 3 * esc, Estilo.TEXTO_SUAVE);
                rec.circulo(cx, cy + 28 * esc, 50 * esc, rojoGlobo);
                rec.cuadradoGirado(cx, cy - 22 * esc, 16 * esc, 45f, rojoGlobo);
                rec.circulo(cx - 16 * esc, cy + 46 * esc, 10 * esc, Estilo.BLANCO, 0.45f);
                break;
            case 2: // foco
                rec.circulo(cx, cy + 22 * esc, 44 * esc, amarilloFoco);
                rec.panel(cx - 20 * esc, cy - 44 * esc, 40 * esc, 38 * esc, acero);
                rec.linea(cx - 14 * esc, cy + 8 * esc, cx - 6 * esc, cy + 34 * esc, 3 * esc, Estilo.NARANJA);
                rec.linea(cx - 6 * esc, cy + 34 * esc, cx + 6 * esc, cy + 8 * esc, 3 * esc, Estilo.NARANJA);
                rec.linea(cx + 6 * esc, cy + 8 * esc, cx + 14 * esc, cy + 34 * esc, 3 * esc, Estilo.NARANJA);
                break;
            case 3: // chip
                for (int k = 0; k < 4; k++) {
                    float d = (-36 + k * 24) * esc;
                    rec.rect(cx - 62 * esc, cy + d - 4 * esc, 18 * esc, 8 * esc, acero);
                    rec.rect(cx + 44 * esc, cy + d - 4 * esc, 18 * esc, 8 * esc, acero);
                    rec.rect(cx + d - 4 * esc, cy + 44 * esc, 8 * esc, 18 * esc, acero);
                    rec.rect(cx + d - 4 * esc, cy - 62 * esc, 8 * esc, 18 * esc, acero);
                }
                rec.panel(cx - 46 * esc, cy - 46 * esc, 92 * esc, 92 * esc, verdeChip);
                rec.rect(cx - 22 * esc, cy - 22 * esc, 44 * esc, 44 * esc, Estilo.VERDE);
                break;
            default: // viga
                rec.rect(cx - 56 * esc, cy + 30 * esc, 112 * esc, 18 * esc, acero);
                rec.rect(cx - 11 * esc, cy - 30 * esc, 22 * esc, 62 * esc, acero);
                rec.rect(cx - 56 * esc, cy - 48 * esc, 112 * esc, 18 * esc, acero);
                break;
        }
        rec.restaurarColor();
    }

    // ---------------- Entrada ----------------
    @Override
    protected void tocarExperimentacion(float x, float y, int puntero) {
        if (fabricando || fin) return;
        for (int i = 0; i < 4; i++) if (fichas[i].contains(x, y)) elegir(i);
    }

    private static String minuscula(String texto) {
        return texto.isEmpty() ? texto : Character.toLowerCase(texto.charAt(0)) + texto.substring(1);
    }

    private void elegir(int i) {
        ContenidoMundo4.Pedido p = ContenidoMundo4.PEDIDOS[pedido];
        Elemento e = juego.catalogo.porZ(opcionesZ[i]);
        if (opcionesZ[i] == p.zCorrecto) {
            colorFicha[i].set(Estilo.VERDE);
            mensajeOk = true;
            mensaje = "¡Fabricando " + p.objeto.toLowerCase() + "! " + e.nombre + ": " + e.propiedades;
            fabricando = true;
            t = 0f;
            if (juego.progreso.descubrir(e.numeroAtomico)) {
                juego.progreso.sumarExperiencia(10);
                juego.progreso.sumarMonedas(5);
            }
            sonido("moneda");
            juego.particulas.explosion(270, BANDA_Y + 80, 30, Estilo.NARANJA, 450f, 10f);
        } else {
            colorFicha[i].set(Estilo.ROJO);
            mensajeOk = false;
            mensaje = e.nombre + " se usa en: " + minuscula(e.aplicaciones) + " Para " + p.objeto.toLowerCase() + " se necesita " + p.necesidad + ".";
            sonido("error");
        }
    }
}

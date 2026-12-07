package io.univalle.guardianes_demo.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import io.univalle.guardianes_demo.Main;
import io.univalle.guardianes_demo.chemistry.CategoriaElemento;
import io.univalle.guardianes_demo.chemistry.Elemento;
import io.univalle.guardianes_demo.missions.ContenidoMundo3;
import io.univalle.guardianes_demo.periodic.ClasificadorPeriodico;
import io.univalle.guardianes_demo.ui.Estilo;

/**
 * MUNDO 3: EXPLORACIÓN PERIÓDICA. El estudiante arrastra (o toca la tarjeta y luego la familia) cada elemento a su familia.
 * La respuesta correcta se decide con la categoría del catálogo; los errores explican qué caracteriza a la familia elegida.
 */
public final class PantallaMundoPeriodico extends PantallaMision {
    private static final int N = ContenidoMundo3.Z_TARJETAS.length;

    private final Elemento[] elementos = new Elemento[N];
    private final CategoriaElemento[] familias = ContenidoMundo3.FAMILIAS;
    private final Rectangle[] zonas = new Rectangle[N];
    private final Rectangle[] tarjetas = new Rectangle[N];
    private final Color[] coloresFamilia = new Color[N];
    private final boolean[] colocada = new boolean[N];
    private final int[] enFamilia = new int[N];
    private final int[] cuenta = new int[N];
    private int seleccionada = -1;
    private boolean arrastrando, movido;
    private float arrX, arrY, inicioX, inicioY;
    private String mensaje = "Arrastra cada elemento a su familia. Toca una familia para leer cómo es.";
    private boolean mensajeOk = true;
    private boolean fin;
    private float temporizador;
    private final Color tmp = new Color();

    public PantallaMundoPeriodico(Main juego) {
        super(juego, new ContenidoMundo3(juego.catalogo));
        for (int i = 0; i < N; i++) {
            elementos[i] = juego.catalogo.porZ(ContenidoMundo3.Z_TARJETAS[i]);
            zonas[i] = new Rectangle(110 + (i % 4) * 450, i < 4 ? 690 : 530, 430, 140);
            tarjetas[i] = new Rectangle(110 + i * 215, 230, 195, 170);
            coloresFamilia[i] = new Color(familias[i].rgba());
        }
    }

    @Override protected PantallaBase siguientePantalla() { return new PantallaMundoFabrica(juego); }

    @Override protected PantallaBase reiniciarMision() { return new PantallaMundoPeriodico(juego); }

    @Override protected void iniciarExperimentacion() { }

    @Override
    protected void actualizarExperimentacion(float dt) {
        if (fin) {
            temporizador -= dt;
            if (temporizador <= 0f) terminarExperimentacion();
        }
    }

    // ---------------- Dibujo ----------------
    @Override
    protected void dibujarExperimentacion() {
        dibujarFondoLaboratorio(0.65f);
        rec.textoCentrado(rec.fM, "Clasifica cada elemento en su familia", 960, 940, Estilo.DORADO);
        for (int i = 0; i < N; i++) dibujarZona(i);
        rec.texto(rec.fS, "Elementos desordenados", 110, 470, Estilo.TEXTO_SUAVE);
        for (int i = 0; i < N; i++) if (!colocada[i] && !(arrastrando && seleccionada == i)) dibujarTarjeta(i, tarjetas[i].x, tarjetas[i].y, i == seleccionada);
        if (arrastrando && seleccionada >= 0) dibujarTarjeta(seleccionada, arrX - 97f, arrY - 85f, true);
        rec.panel(110, 60, 1700, 130, Estilo.PANEL);
        rec.restaurarColor();
        rec.textoEnvuelto(rec.fS, mensaje, 140, 170, 1640, mensajeOk ? Estilo.TEXTO_SUAVE : Estilo.NARANJA);
        if (fin) {
            rec.panel(560, 420, 800, 140, Estilo.PANEL);
            rec.restaurarColor();
            rec.textoCentrado(rec.fL, "¡Torre ordenada!", 960, 490, Estilo.DORADO);
        }
    }

    private void dibujarZona(int b) {
        Rectangle z = zonas[b];
        tmp.set(coloresFamilia[b]);
        rec.panel(z.x, z.y, z.width, z.height, tmp.mul(0.55f, 0.55f, 0.55f, 1f));
        rec.panel(z.x + 4, z.y + 4, z.width - 8, z.height - 8, Estilo.PANEL);
        rec.panel(z.x + 4, z.y + z.height - 46, z.width - 8, 42, coloresFamilia[b]);
        rec.restaurarColor();
        rec.textoCentrado(rec.fS, familias[b].etiqueta(), z.x + z.width / 2f, z.y + z.height - 25, Estilo.BLANCO);
        for (int i = 0; i < N; i++) {
            if (colocada[i] && enFamilia[i] == b) {
                rec.panel(z.x + 20, z.y + 14, 100, 66, coloresFamilia[b]);
                rec.restaurarColor();
                rec.textoCentrado(rec.fM, elementos[i].simbolo, z.x + 70, z.y + 52, Estilo.BLANCO);
                rec.texto(rec.fS, elementos[i].nombre, z.x + 135, z.y + 70, Estilo.BLANCO);
                rec.texto(rec.fS, "G" + elementos[i].grupoTexto() + " · P" + elementos[i].periodo, z.x + 135, z.y + 38, Estilo.TEXTO_SUAVE);
            }
        }
        if (cuenta[b] == 0) rec.textoCentrado(rec.fS, "Suelta aquí", z.x + z.width / 2f, z.y + 50, Estilo.GRIS);
    }

    private void dibujarTarjeta(int i, float x, float y, boolean resaltada) {
        Elemento e = elementos[i];
        rec.panel(x, y - 6, 195, 170, Estilo.SOMBRA);
        rec.panel(x, y, 195, 170, resaltada ? Estilo.PANEL_CLARO : Estilo.PANEL);
        rec.restaurarColor();
        rec.textoCentrado(rec.fL, e.simbolo, x + 97, y + 112, Estilo.BLANCO);
        rec.textoCentrado(rec.fS, e.nombre, x + 97, y + 62, Estilo.BLANCO);
        rec.textoCentrado(rec.fS, "Z " + e.numeroAtomico + " · G" + e.grupoTexto() + " · P" + e.periodo, x + 97, y + 26, Estilo.CIAN);
        if (resaltada) {
            rec.rect(x, y, 195, 5, Estilo.DORADO);
            rec.restaurarColor();
        }
    }

    // ---------------- Entrada ----------------
    @Override
    protected void tocarExperimentacion(float x, float y, int puntero) {
        if (fin) return;
        for (int i = 0; i < N; i++) {
            if (!colocada[i] && tarjetas[i].contains(x, y)) {
                seleccionada = i;
                arrastrando = true;
                movido = false;
                inicioX = x;
                inicioY = y;
                arrX = x;
                arrY = y;
                sonido("toque");
                return;
            }
        }
        for (int b = 0; b < N; b++) {
            if (zonas[b].contains(x, y)) {
                if (seleccionada >= 0) colocar(seleccionada, b);
                else describirFamilia(b);
                return;
            }
        }
    }

    @Override
    protected void arrastrarExperimentacion(float x, float y, int puntero) {
        if (!arrastrando) return;
        arrX = x;
        arrY = y;
        if (Math.abs(x - inicioX) + Math.abs(y - inicioY) > 24f) movido = true;
    }

    @Override
    protected void soltarExperimentacion(float x, float y, int puntero) {
        if (!arrastrando) return;
        arrastrando = false;
        if (!movido) return; // un toque simple deja la tarjeta seleccionada
        for (int b = 0; b < N; b++) {
            if (zonas[b].contains(x, y)) {
                colocar(seleccionada, b);
                return;
            }
        }
    }

    private void describirFamilia(int b) {
        mensaje = familias[b].etiqueta() + ": " + ClasificadorPeriodico.descripcionFamilia(familias[b]);
        mensajeOk = true;
    }

    private void colocar(int carta, int familia) {
        Elemento e = elementos[carta];
        if (e.categoria == familias[familia]) {
            colocada[carta] = true;
            enFamilia[carta] = familia;
            cuenta[familia]++;
            seleccionada = -1;
            mensajeOk = true;
            mensaje = "¡Correcto! " + e.nombre + " está en el grupo " + e.grupoTexto() + ", período " + e.periodo + ": " + e.categoria.etiqueta() + ".";
            if (juego.progreso.descubrir(e.numeroAtomico)) {
                juego.progreso.sumarExperiencia(10);
                juego.progreso.sumarMonedas(5);
            }
            sonido("acierto");
            juego.particulas.explosion(zonas[familia].x + 70, zonas[familia].y + 50, 22, coloresFamilia[familia], 380f, 10f);
            comprobarFin();
        } else {
            mensajeOk = false;
            mensaje = e.nombre + " (grupo " + e.grupoTexto() + ", período " + e.periodo + ") no es de la familia " + familias[familia].etiqueta()
                    + ". Esa familia: " + ClasificadorPeriodico.descripcionFamilia(familias[familia]);
            sonido("error");
        }
    }

    private void comprobarFin() {
        for (boolean c : colocada) if (!c) return;
        fin = true;
        temporizador = 1.8f;
        juego.particulas.celebracion(960, 300, 90);
        sonido("victoria");
    }
}

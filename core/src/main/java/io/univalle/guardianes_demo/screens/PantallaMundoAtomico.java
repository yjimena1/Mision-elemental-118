package io.univalle.guardianes_demo.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import io.univalle.guardianes_demo.Main;
import io.univalle.guardianes_demo.chemistry.Atomo;
import io.univalle.guardianes_demo.chemistry.CalculadoraAtomica;
import io.univalle.guardianes_demo.chemistry.ConfiguracionElectronica;
import io.univalle.guardianes_demo.chemistry.Elemento;
import io.univalle.guardianes_demo.chemistry.ResultadoValidacion;
import io.univalle.guardianes_demo.entities.DibujoAtomo;
import io.univalle.guardianes_demo.missions.ContenidoMundo2;
import io.univalle.guardianes_demo.ui.Boton;
import io.univalle.guardianes_demo.ui.Estilo;

import java.util.Arrays;

/**
 * MUNDO 2: CONSTRUCCIÓN ATÓMICA. El estudiante arrastra protones, neutrones y electrones hasta sus posiciones
 * (núcleo u órbitas) para construir el hierro-56. La verificación usa CalculadoraAtomica y ConfiguracionElectronica.
 */
public final class PantallaMundoAtomico extends PantallaMision {
    private static final float CX = 980f, CY = 520f, R_NUCLEO = 130f, R_EXTERNO = 400f;
    private static final int CAPAS = 4;
    private static final int[] CAPACIDAD = {2, 8, 18, 32};
    private static final int MAX_PROTONES = 60, MAX_NEUTRONES = 70;
    private static final float[] PILA_Y = {780f, 580f, 380f};
    private static final String[] NOMBRES = {"Protón", "Neutrón", "Electrón"};
    private static final String[] PLURAL = {"Protones", "Neutrones", "Electrones"};

    private final ContenidoMundo2 mundo;
    private final Atomo objetivo;
    private final Elemento fe;
    private final int[] capasObjetivo;
    private int protones, neutrones;
    private final int[] electrones = new int[CAPAS];

    private final Boton[] menos = new Boton[3], mas1 = new Boton[3], mas5 = new Boton[2];
    private final Boton botonVerificar = new Boton(1470, 290, 390, 84, "VERIFICAR", Estilo.VERDE);
    private final Boton botonPista = new Boton(1470, 190, 390, 70, "PISTA", Estilo.NARANJA);
    private int arrastrando = -1;
    private float arrastreX, arrastreY;
    private String mensaje = "Arrastra las partículas al átomo.";
    private boolean mensajeOk;
    private boolean pistaVisible;
    private final Rectangle zonaPila = new Rectangle();
    private final Color tmp = new Color();

    public PantallaMundoAtomico(Main juego) {
        super(juego, new ContenidoMundo2(juego.catalogo));
        mundo = (ContenidoMundo2) contenido;
        objetivo = mundo.atomoObjetivo();
        fe = mundo.elemento();
        capasObjetivo = ConfiguracionElectronica.electronesPorCapa(fe.numeroAtomico);
        for (int t = 0; t < 3; t++) {
            menos[t] = new Boton(240, PILA_Y[t] - 30, 80, 60, "−", Estilo.GRIS);
            mas1[t] = new Boton(330, PILA_Y[t] - 30, 90, 60, "+1", Estilo.AZUL);
            if (t < 2) mas5[t] = new Boton(430, PILA_Y[t] - 30, 90, 60, "+5", Estilo.MORADO);
        }
    }

    @Override protected PantallaBase siguientePantalla() { return new PantallaMundoPeriodico(juego); }

    @Override protected PantallaBase reiniciarMision() { return new PantallaMundoAtomico(juego); }

    @Override protected void iniciarExperimentacion() { mensaje = "Arrastra las partículas al átomo."; }

    @Override protected void actualizarExperimentacion(float dt) { }

    private int totalElectrones() {
        int s = 0;
        for (int e : electrones) s += e;
        return s;
    }

    // ---------------- Dibujo ----------------
    @Override
    protected void dibujarExperimentacion() {
        dibujarFondoLaboratorio(0.62f);
        rec.textoCentrado(rec.fM, "Construye el átomo neutro de " + CalculadoraAtomica.notacionIsotopo(fe, ContenidoMundo2.NUMERO_MASICO), 960, 945, Estilo.DORADO);
        // Bandeja de partículas
        rec.panel(40, 290, 500, 610, Estilo.PANEL);
        rec.restaurarColor();
        for (int t = 0; t < 3; t++) dibujarPila(t);
        // Átomo
        rec.panel(570, 130, 820, 780, Estilo.PANEL);
        rec.restaurarColor();
        DibujoAtomo.dibujar(rec, CX, CY, protones, neutrones, electrones, tiempo, R_NUCLEO, R_EXTERNO);
        for (int i = 0; i < CAPAS; i++) {
            float r = DibujoAtomo.radioCapa(i, CAPAS, R_NUCLEO, R_EXTERNO);
            rec.textoCentrado(rec.fS, "n=" + (i + 1), CX + r * 0.707f + 24, CY - r * 0.707f - 18, Estilo.TEXTO_SUAVE);
        }
        // Panel de datos
        rec.panel(1420, 130, 460, 780, Estilo.PANEL);
        rec.restaurarColor();
        dibujarDatos();
        botonVerificar.dibujar(rec, botonVerificar == botonPresionado);
        botonPista.dibujar(rec, botonPista == botonPresionado, rec.fS);
        // Partícula arrastrada
        if (arrastrando >= 0) {
            rec.circulo(arrastreX, arrastreY, 30f, colorParticula(arrastrando), 0.95f);
            rec.restaurarColor();
        }
    }

    private Color colorParticula(int tipo) {
        return tipo == 0 ? DibujoAtomo.PROTON : tipo == 1 ? DibujoAtomo.NEUTRON : DibujoAtomo.ELECTRON;
    }

    private void dibujarPila(int t) {
        float y = PILA_Y[t];
        rec.circulo(130, y, 62f, colorParticula(t), 0.3f);
        rec.circulo(130, y, 44f, colorParticula(t));
        rec.restaurarColor();
        rec.textoCentrado(rec.fM, t == 0 ? "+" : t == 1 ? "0" : "−", 130, y, Estilo.FONDO);
        rec.texto(rec.fS, NOMBRES[t], 70, y + 105, Estilo.BLANCO);
        int cantidad = t == 0 ? protones : t == 1 ? neutrones : totalElectrones();
        rec.texto(rec.fS, "Colocados: " + cantidad, 240, y + 80, Estilo.CIAN);
        menos[t].dibujar(rec, menos[t] == botonPresionado, rec.fS);
        mas1[t].dibujar(rec, mas1[t] == botonPresionado, rec.fS);
        if (t < 2) mas5[t].dibujar(rec, mas5[t] == botonPresionado, rec.fS);
    }

    private void dibujarDatos() {
        rec.texto(rec.fM, "OBJETIVO", 1450, 890, Estilo.DORADO);
        float h = rec.textoEnvuelto(rec.fS, "Átomo neutro de " + fe.nombre + "-" + ContenidoMundo2.NUMERO_MASICO + ": Z = " + fe.numeroAtomico
                + " y A = " + ContenidoMundo2.NUMERO_MASICO + ". ¿Cuántos neutrones y electrones necesitas?", 1450, 840, 400, Estilo.BLANCO);
        float y = 820 - h - 20;
        int e = totalElectrones();
        rec.texto(rec.fS, "Protones: " + protones, 1450, y, DibujoAtomo.PROTON);
        rec.texto(rec.fS, "Neutrones: " + neutrones, 1450, y - 36, DibujoAtomo.NEUTRON);
        rec.texto(rec.fS, "Electrones: " + e, 1450, y - 72, DibujoAtomo.ELECTRON);
        rec.texto(rec.fS, "A = " + CalculadoraAtomica.numeroMasico(protones, neutrones) + "   Carga = " + signo(CalculadoraAtomica.carga(protones, e)),
                1450, y - 112, Estilo.BLANCO);
        float yMensaje = y - 160;
        rec.textoEnvuelto(rec.fS, pistaVisible ? "Pista: N = A − Z. En un átomo neutro, electrones = protones. Los electrones llenan las capas de adentro hacia afuera; la cuarta capa del hierro tiene pocos." : mensaje,
                1450, yMensaje, 400, pistaVisible ? Estilo.CIAN : (mensajeOk ? Estilo.VERDE_CLARO : Estilo.NARANJA));
    }

    private static String signo(int carga) { return carga > 0 ? "+" + carga : Integer.toString(carga); }

    // ---------------- Entrada ----------------
    @Override
    protected void tocarExperimentacion(float x, float y, int puntero) {
        botonPresionado = null;
        for (int t = 0; t < 3; t++) {
            float dx = x - 130f, dy = y - PILA_Y[t];
            if (dx * dx + dy * dy < 80f * 80f) {
                arrastrando = t;
                arrastreX = x;
                arrastreY = y;
                pistaVisible = false;
                return;
            }
            if (menos[t].contiene(x, y)) botonPresionado = menos[t];
            if (mas1[t].contiene(x, y)) botonPresionado = mas1[t];
            if (t < 2 && mas5[t].contiene(x, y)) botonPresionado = mas5[t];
        }
        if (botonVerificar.contiene(x, y)) botonPresionado = botonVerificar;
        if (botonPista.contiene(x, y)) botonPresionado = botonPista;
    }

    @Override
    protected void arrastrarExperimentacion(float x, float y, int puntero) {
        if (arrastrando >= 0) {
            arrastreX = x;
            arrastreY = y;
        }
    }

    @Override
    protected void soltarExperimentacion(float x, float y, int puntero) {
        if (arrastrando >= 0) {
            soltarParticula(arrastrando, x, y);
            arrastrando = -1;
            return;
        }
        Boton b = botonPresionado;
        if (b == null || !b.contiene(x, y)) return;
        for (int t = 0; t < 3; t++) {
            if (b == menos[t]) quitar(t);
            else if (b == mas1[t]) agregarDirecto(t, 1);
            else if (t < 2 && b == mas5[t]) agregarDirecto(t, 5);
        }
        if (b == botonVerificar) verificar();
        else if (b == botonPista) pistaVisible = !pistaVisible;
    }

    private void soltarParticula(int tipo, float x, float y) {
        float d = (float) Math.sqrt((x - CX) * (x - CX) + (y - CY) * (y - CY));
        float zonaNucleo = R_NUCLEO * 1.2f;
        if (tipo < 2) {
            if (d <= zonaNucleo) agregarNucleo(tipo, 1);
            else if (d <= R_EXTERNO + 40f) error("Los protones y los neutrones forman el núcleo, en el centro del átomo.");
            else error("Suelta la partícula sobre el átomo.");
            return;
        }
        if (d <= zonaNucleo) {
            error("Los electrones no están en el núcleo: giran alrededor, en las capas.");
            return;
        }
        int capa = -1;
        float mejor = Float.MAX_VALUE;
        for (int i = 0; i < CAPAS; i++) {
            float dist = Math.abs(d - DibujoAtomo.radioCapa(i, CAPAS, R_NUCLEO, R_EXTERNO));
            if (dist < mejor) { mejor = dist; capa = i; }
        }
        if (d > R_EXTERNO + 50f || capa < 0) {
            error("Suelta el electrón sobre una de las órbitas del átomo.");
            return;
        }
        agregarElectron(capa);
    }

    private void agregarNucleo(int tipo, int cantidad) {
        if (tipo == 0) {
            if (protones + cantidad > MAX_PROTONES) { error("Ya no caben más protones en este modelo."); return; }
            protones += cantidad;
        } else {
            if (neutrones + cantidad > MAX_NEUTRONES) { error("Ya no caben más neutrones en este modelo."); return; }
            neutrones += cantidad;
        }
        ok(tipo == 0 ? "Protón colocado en el núcleo." : "Neutrón colocado en el núcleo.");
    }

    private void agregarElectron(int capa) {
        if (electrones[capa] >= CAPACIDAD[capa]) {
            error("La capa n = " + (capa + 1) + " admite como máximo " + CAPACIDAD[capa] + " electrones (2n²). Prueba en otra capa.");
            return;
        }
        electrones[capa]++;
        ok("Electrón colocado en la capa n = " + (capa + 1) + ".");
    }

    /** Botones +1 y +5: protones y neutrones van al núcleo; el electrón se coloca en la primera capa con espacio. */
    private void agregarDirecto(int tipo, int cantidad) {
        if (tipo < 2) {
            agregarNucleo(tipo, cantidad);
            return;
        }
        for (int i = 0; i < CAPAS; i++) {
            if (electrones[i] < CAPACIDAD[i]) {
                agregarElectron(i);
                return;
            }
        }
        error("Todas las capas del modelo están completas.");
    }

    private void quitar(int tipo) {
        if (tipo == 0 && protones > 0) protones--;
        else if (tipo == 1 && neutrones > 0) neutrones--;
        else if (tipo == 2) {
            for (int i = CAPAS - 1; i >= 0; i--) {
                if (electrones[i] > 0) { electrones[i]--; break; }
            }
        }
        mensaje = "Partícula retirada.";
        mensajeOk = true;
    }

    private void verificar() {
        pistaVisible = false;
        int total = totalElectrones();
        ResultadoValidacion r = CalculadoraAtomica.validar(objetivo, protones, neutrones, total);
        boolean capasBien = Arrays.equals(recortar(electrones), capasObjetivo);
        if (r.correcto() && capasBien) {
            mensaje = "¡Átomo perfecto! " + CalculadoraAtomica.notacionIsotopo(fe, ContenidoMundo2.NUMERO_MASICO) + " con " + protones + " protones, "
                    + neutrones + " neutrones y " + total + " electrones.";
            mensajeOk = true;
            sonido("acierto");
            juego.particulas.explosion(CX, CY, 60, Estilo.CIAN, 700f, 14f);
            juego.progreso.descubrir(fe.numeroAtomico);
            terminarExperimentacion();
        } else if (r.correcto()) {
            error("Las cantidades son correctas, pero revisa cómo se reparten los electrones: se llenan de adentro hacia afuera.");
        } else {
            error(r.mensaje);
        }
    }

    private static int[] recortar(int[] capas) {
        int n = capas.length;
        while (n > 1 && capas[n - 1] == 0) n--;
        return Arrays.copyOf(capas, n);
    }

    private void ok(String texto) {
        mensaje = texto;
        mensajeOk = true;
        sonido("moneda");
    }

    private void error(String texto) {
        mensaje = texto;
        mensajeOk = false;
        sonido("error");
    }
}

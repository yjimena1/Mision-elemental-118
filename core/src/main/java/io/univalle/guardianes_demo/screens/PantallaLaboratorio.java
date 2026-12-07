package io.univalle.guardianes_demo.screens;

import io.univalle.guardianes_demo.Main;
import io.univalle.guardianes_demo.chemistry.CalculadoraAtomica;
import io.univalle.guardianes_demo.chemistry.ConfiguracionElectronica;
import io.univalle.guardianes_demo.chemistry.Elemento;
import io.univalle.guardianes_demo.entities.DibujoAtomo;
import io.univalle.guardianes_demo.ui.Boton;
import io.univalle.guardianes_demo.ui.Deslizador;
import io.univalle.guardianes_demo.ui.Estilo;

/**
 * Laboratorio interactivo: el estudiante cambia protones, neutrones y electrones con deslizadores o botones
 * y ve al instante el elemento, Z, A, carga, masa aproximada, capas y configuración electrónica.
 * Usa las mismas clases de cálculo que las misiones.
 */
public final class PantallaLaboratorio extends PantallaBase {
    private static final int[][] PRESETS = {{1, 0}, {6, 6}, {8, 8}, {26, 30}, {79, 118}};
    private static final String[] ETIQUETAS_PRESETS = {"H-1", "C-12", "O-16", "Fe-56", "Au-197"};

    private final Boton volver;
    private final Deslizador[] deslizadores = new Deslizador[3];
    private final Boton[] menos = new Boton[3], mas = new Boton[3], presets = new Boton[PRESETS.length];
    private int cacheP = -1, cacheN = -1, cacheE = -1;
    private Elemento elemento;
    private int[] capas = new int[0];
    private String tituloElemento = "", lineaNumeros = "", lineaCarga = "", lineaMasa = "", lineaCapas = "", lineaConfig = "", aviso = "";

    public PantallaLaboratorio(Main juego) {
        super(juego);
        volver = crearBotonVolver();
        int[] maximos = {118, 180, 120};
        int[] iniciales = {6, 6, 6};
        for (int i = 0; i < 3; i++) {
            float y = 800 - i * 130;
            deslizadores[i] = new Deslizador(1110, y, 500, i == 0 ? 1 : 0, maximos[i], iniciales[i]);
            menos[i] = new Boton(1000, y - 22, 70, 62, "−", Estilo.GRIS);
            mas[i] = new Boton(1680, y - 22, 70, 62, "+", Estilo.GRIS);
        }
        for (int i = 0; i < presets.length; i++) presets[i] = new Boton(990 + i * 172, 46, 160, 62, ETIQUETAS_PRESETS[i], Estilo.MORADO);
        recalcular();
    }

    private void recalcular() {
        int p = deslizadores[0].valor(), n = deslizadores[1].valor(), e = deslizadores[2].valor();
        if (p == cacheP && n == cacheN && e == cacheE) return;
        cacheP = p; cacheN = n; cacheE = e;
        elemento = juego.catalogo.porZ(p);
        int a = CalculadoraAtomica.numeroMasico(p, n);
        int carga = CalculadoraAtomica.carga(p, e);
        capas = ConfiguracionElectronica.electronesPorCapaIon(p, e);
        tituloElemento = elemento.nombre + " (" + elemento.simbolo + ")  —  " + CalculadoraAtomica.notacionIsotopo(elemento, a);
        lineaNumeros = "Número atómico Z = " + p + "      Número másico A = " + p + " + " + n + " = " + a;
        lineaCarga = "Carga = " + p + " − " + e + " = " + (carga > 0 ? "+" : "") + carga + "  →  " + CalculadoraAtomica.describirCarga(carga);
        lineaMasa = "Masa aproximada: " + CalculadoraAtomica.masaAproximada(p, n) + " u";
        StringBuilder sb = new StringBuilder("Capas: ");
        for (int i = 0; i < capas.length; i++) sb.append(i > 0 ? " · " : "").append(capas[i]);
        lineaCapas = e == 0 ? "Capas: sin electrones" : sb.toString();
        lineaConfig = e == 0 ? "Configuración electrónica: —" : "Configuración electrónica: " + ConfiguracionElectronica.completaIon(p, e);
        if (Math.abs(carga) > 4) aviso = "Una carga tan grande es poco común en la naturaleza.";
        else if (n == 0 && p > 1) aviso = "Un núcleo con varios protones y sin neutrones no sería estable.";
        else aviso = carga == 0 ? "Átomo neutro: protones = electrones." : "";
    }

    @Override
    protected void actualizar(float dt) { recalcular(); }

    @Override
    protected void dibujar() {
        dibujarFondoLaboratorio(0.78f);
        dibujarTitulo("LABORATORIO ATÓMICO");
        volver.dibujar(rec, volver == botonPresionado);

        rec.panel(60, 130, 880, 790, Estilo.PANEL);
        rec.restaurarColor();
        DibujoAtomo.dibujar(rec, 500, 525, cacheP, cacheN, capas, tiempo, 95f, 370f);

        rec.panel(960, 130, 900, 790, Estilo.PANEL);
        rec.restaurarColor();
        String[] nombres = {"Protones", "Neutrones", "Electrones"};
        com.badlogic.gdx.graphics.Color[] colores = {DibujoAtomo.PROTON, DibujoAtomo.NEUTRON, DibujoAtomo.ELECTRON};
        for (int i = 0; i < 3; i++) {
            float y = 800 - i * 130;
            rec.texto(rec.fM, nombres[i], 1000, y + 80, Estilo.BLANCO);
            rec.textoDerecha(rec.fM, Integer.toString(deslizadores[i].valor()), 1750, y + 80, colores[i]);
            menos[i].dibujar(rec, menos[i] == botonPresionado, rec.fL);
            mas[i].dibujar(rec, mas[i] == botonPresionado, rec.fL);
            deslizadores[i].dibujar(rec, colores[i]);
        }
        rec.texto(rec.fM, tituloElemento, 1000, 500, Estilo.DORADO);
        float y = 440;
        y -= rec.textoEnvuelto(rec.fS, lineaNumeros, 1000, y, 820, Estilo.BLANCO) + 12;
        y -= rec.textoEnvuelto(rec.fS, lineaCarga, 1000, y, 820, Estilo.BLANCO) + 12;
        y -= rec.textoEnvuelto(rec.fS, lineaMasa, 1000, y, 820, Estilo.BLANCO) + 12;
        y -= rec.textoEnvuelto(rec.fS, lineaCapas, 1000, y, 820, Estilo.CIAN) + 12;
        y -= rec.textoEnvuelto(rec.fS, lineaConfig, 1000, y, 820, Estilo.CIAN) + 12;
        if (!aviso.isEmpty()) rec.textoEnvuelto(rec.fS, aviso, 1000, y, 820, Estilo.NARANJA);
        rec.texto(rec.fS, "Ejemplos:", 800, 110, Estilo.TEXTO_SUAVE);
        for (Boton b : presets) b.dibujar(rec, b == botonPresionado, rec.fS);
    }

    @Override
    protected void alTocar(float x, float y, int puntero) {
        botonPresionado = null;
        for (Deslizador d : deslizadores) if (d.toque(x, y)) return;
        if (volver.contiene(x, y)) botonPresionado = volver;
        for (int i = 0; i < 3; i++) {
            if (menos[i].contiene(x, y)) { botonPresionado = menos[i]; deslizadores[i].establecer(deslizadores[i].valor() - 1); }
            if (mas[i].contiene(x, y)) { botonPresionado = mas[i]; deslizadores[i].establecer(deslizadores[i].valor() + 1); }
        }
        for (Boton b : presets) if (b.contiene(x, y)) botonPresionado = b;
        if (botonPresionado != null) sonido("toque");
    }

    @Override
    protected void alArrastrar(float x, float y, int puntero) {
        for (Deslizador d : deslizadores) d.arrastre(x);
    }

    @Override
    protected void alSoltar(float x, float y, int puntero) {
        for (Deslizador d : deslizadores) d.soltar();
        Boton b = botonPresionado;
        if (b == null || !b.contiene(x, y)) return;
        if (b == volver) alAtras();
        for (int i = 0; i < presets.length; i++) {
            if (b == presets[i]) {
                deslizadores[0].establecer(PRESETS[i][0]);
                deslizadores[1].establecer(PRESETS[i][1]);
                deslizadores[2].establecer(PRESETS[i][0]);
                sonido("moneda");
            }
        }
    }

    @Override
    protected void alAtras() { juego.irA(new PantallaMenu(juego)); }
}

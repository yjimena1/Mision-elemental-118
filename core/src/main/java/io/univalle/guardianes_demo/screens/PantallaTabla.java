package io.univalle.guardianes_demo.screens;

import com.badlogic.gdx.graphics.Color;
import io.univalle.guardianes_demo.Main;
import io.univalle.guardianes_demo.chemistry.CategoriaElemento;
import io.univalle.guardianes_demo.chemistry.Elemento;
import io.univalle.guardianes_demo.periodic.ClasificadorPeriodico;
import io.univalle.guardianes_demo.periodic.LayoutTabla;
import io.univalle.guardianes_demo.progress.ProgresoJugador;
import io.univalle.guardianes_demo.ui.Boton;
import io.univalle.guardianes_demo.ui.Estilo;

/**
 * Tabla periódica interactiva de los 118 elementos.
 * Bloqueado (?), descubierto (iluminado) y dominado (borde dorado con estrella). Permite resaltar por familia, grupo o período.
 */
public final class PantallaTabla extends PantallaBase {
    private static final float X0 = 60f, PASO_X = 100f, ANCHO_CELDA = 96f, ALTO_CELDA = 74f, PASO_Y = 78f;
    private static final float Y_FILA1 = 826f;

    private static final String[] ETIQUETAS_CORTAS = {"Alcalinos", "Alcalinotérreos", "Transición", "Otros metales", "Metaloides",
            "No metales", "Halógenos", "Gases nobles", "Lantánidos", "Actínidos"};

    private final Boton volver;
    private final Boton[] chips;
    private final CategoriaElemento[] categorias = CategoriaElemento.values();
    private CategoriaElemento filtroCategoria;
    private int filtroGrupo;
    private int filtroPeriodo;
    private final Color color = new Color();

    public PantallaTabla(Main juego) {
        super(juego);
        volver = crearBotonVolver();
        chips = new Boton[categorias.length + 1];
        for (int i = 0; i < chips.length; i++) {
            int col = i % 4, fila = i / 4;
            String texto = i == 0 ? "TODAS" : ETIQUETAS_CORTAS[i - 1];
            Color c = i == 0 ? Estilo.GRIS : colorDe(categorias[i - 1]);
            chips[i] = new Boton(X0 + 2 * PASO_X + 14 + col * 242, 806 - fila * 58, 236, 50, texto, c);
        }
    }

    private static Color colorDe(CategoriaElemento c) {
        return new Color(c.rgba());
    }

    private float xCelda(int z) { return X0 + (LayoutTabla.columna(z) - 1) * PASO_X; }

    private static float yFila(int fila) {
        if (fila <= 7) return Y_FILA1 - (fila - 1) * PASO_Y;
        return Y_FILA1 - 6 * PASO_Y - PASO_Y - 30f - (fila - 9) * PASO_Y;
    }

    @Override
    protected void actualizar(float dt) { }

    private boolean resaltado(Elemento e) {
        if (filtroCategoria != null) return e.categoria == filtroCategoria;
        if (filtroGrupo != 0) return e.grupo == filtroGrupo;
        if (filtroPeriodo != 0) return e.periodo == filtroPeriodo;
        return true;
    }

    @Override
    protected void dibujar() {
        ProgresoJugador p = juego.progreso;
        rec.rect(0, 0, Estilo.ANCHO, Estilo.ALTO, Estilo.FONDO);
        dibujarTitulo("TABLA PERIÓDICA");
        volver.dibujar(rec, volver == botonPresionado);
        rec.textoDerecha(rec.fS, "Descubiertos " + p.totalDescubiertos() + "/118   ★ Dominados " + p.totalDominados(), Estilo.ANCHO - 40, Estilo.ALTO - 50, Estilo.DORADO);

        // Números de grupo y período
        for (int g = 1; g <= 18; g++) {
            boolean sel = filtroGrupo == g;
            rec.textoCentrado(rec.fS, Integer.toString(g), X0 + (g - 1) * PASO_X + ANCHO_CELDA / 2f, 915, sel ? Estilo.DORADO : Estilo.TEXTO_SUAVE);
        }
        for (int per = 1; per <= 7; per++) {
            rec.textoCentrado(rec.fS, Integer.toString(per), 30, yFila(per) + ALTO_CELDA / 2f, filtroPeriodo == per ? Estilo.DORADO : Estilo.TEXTO_SUAVE);
        }

        for (int z = 1; z <= 118; z++) dibujarCelda(z);
        dibujarMarcador(6, "57–71", CategoriaElemento.LANTANIDO);
        dibujarMarcador(7, "89–103", CategoriaElemento.ACTINIDO);

        // Filtros por familia (en el hueco superior de la tabla)
        for (int i = 0; i < chips.length; i++) {
            boolean activo = i == 0 ? (filtroCategoria == null && filtroGrupo == 0 && filtroPeriodo == 0) : filtroCategoria == categorias[i - 1];
            chips[i].dibujar(rec, chips[i] == botonPresionado || activo, rec.fS);
        }
        rec.textoEnvuelto(rec.fS, descripcionFiltro(), 60, 108, 1800, Estilo.BLANCO);
        rec.restaurarColor();
    }

    private String descripcionFiltro() {
        if (filtroCategoria != null) return filtroCategoria.etiqueta() + ": " + ClasificadorPeriodico.descripcionFamilia(filtroCategoria);
        if (filtroGrupo != 0) return "Grupo " + filtroGrupo + ": " + ClasificadorPeriodico.delGrupo(juego.catalogo, filtroGrupo).size()
                + " elementos. Los elementos de un mismo grupo (columna) tienen propiedades químicas parecidas.";
        if (filtroPeriodo != 0) return "Período " + filtroPeriodo + ": " + ClasificadorPeriodico.elementosEnPeriodo(filtroPeriodo)
                + " elementos. Los elementos de un período (fila) tienen el mismo número de capas electrónicas.";
        return "Toca una familia, un grupo (arriba) o un período (izquierda) para resaltarlo, o un elemento para abrir su ficha. Las filas son períodos y las columnas son grupos.";
    }

    private void dibujarCelda(int z) {
        Elemento e = juego.catalogo.porZ(z);
        float x = xCelda(z), y = yFila(LayoutTabla.fila(z));
        boolean descubierto = juego.progreso.estaDescubierto(z), dominado = juego.progreso.estaDominado(z);
        float alfa = resaltado(e) ? 1f : 0.22f;
        color.set(e.categoria.rgba());
        if (descubierto) {
            if (dominado) rec.panel(x - 3, y - 3, ANCHO_CELDA + 6, ALTO_CELDA + 6, Estilo.DORADO);
            rec.panel(x, y, ANCHO_CELDA, ALTO_CELDA, color.a == 1f ? tinte(color, alfa) : color);
            rec.restaurarColor();
            blancoAlfa.set(1f, 1f, 1f, alfa);
            rec.texto(rec.fS, Integer.toString(z), x + 6, y + ALTO_CELDA - 2, blancoAlfa);
            rec.textoCentrado(rec.fM, e.simbolo, x + ANCHO_CELDA / 2f, y + 26, blancoAlfa);
            if (dominado) rec.textoDerecha(rec.fS, "★", x + ANCHO_CELDA - 6, y + ALTO_CELDA - 2, Estilo.DORADO);
        } else {
            rec.panel(x, y, ANCHO_CELDA, ALTO_CELDA, tinte(Estilo.GRIS, alfa));
            rec.rect(x + 10, y + 4, ANCHO_CELDA - 20, 5, color, alfa * 0.8f);
            rec.restaurarColor();
            rec.texto(rec.fS, Integer.toString(z), x + 6, y + ALTO_CELDA - 2, Estilo.TEXTO_SUAVE);
            rec.textoCentrado(rec.fM, "?", x + ANCHO_CELDA / 2f, y + 28, Estilo.TEXTO_SUAVE);
        }
        rec.restaurarColor();
    }

    private final Color mezcla = new Color();
    private final Color blancoAlfa = new Color();

    private Color tinte(Color base, float alfa) {
        return mezcla.set(base.r, base.g, base.b, alfa);
    }

    private void dibujarMarcador(int fila, String texto, CategoriaElemento cat) {
        float x = X0 + 2 * PASO_X, y = yFila(fila);
        color.set(cat.rgba());
        rec.panel(x, y, ANCHO_CELDA, ALTO_CELDA, tinte(color, resaltadoMarcador(cat) ? 0.45f : 0.12f));
        rec.restaurarColor();
        rec.textoCentrado(rec.fS, texto, x + ANCHO_CELDA / 2f, y + ALTO_CELDA / 2f, Estilo.BLANCO);
    }

    private boolean resaltadoMarcador(CategoriaElemento cat) {
        return filtroCategoria == null ? (filtroGrupo == 0 && filtroPeriodo == 0) : filtroCategoria == cat;
    }

    private int elementoEn(float x, float y) {
        for (int z = 1; z <= 118; z++) {
            float cx = xCelda(z), cy = yFila(LayoutTabla.fila(z));
            if (x >= cx && x <= cx + ANCHO_CELDA && y >= cy && y <= cy + ALTO_CELDA) return z;
        }
        return -1;
    }

    @Override
    protected void alTocar(float x, float y, int puntero) {
        botonPresionado = null;
        if (volver.contiene(x, y)) botonPresionado = volver;
        for (Boton b : chips) if (b.contiene(x, y)) botonPresionado = b;
        if (botonPresionado != null) {
            sonido("toque");
            return;
        }
        if (y >= 895 && y <= 945 && x >= X0) {
            int g = (int) ((x - X0) / PASO_X) + 1;
            if (g >= 1 && g <= 18) {
                filtroGrupo = filtroGrupo == g ? 0 : g;
                filtroCategoria = null;
                filtroPeriodo = 0;
                sonido("toque");
            }
            return;
        }
        if (x < X0 - 6) {
            for (int per = 1; per <= 7; per++) {
                float cy = yFila(per);
                if (y >= cy && y <= cy + ALTO_CELDA) {
                    filtroPeriodo = filtroPeriodo == per ? 0 : per;
                    filtroCategoria = null;
                    filtroGrupo = 0;
                    sonido("toque");
                }
            }
            return;
        }
        int z = elementoEn(x, y);
        if (z > 0) {
            sonido("toque");
            juego.irA(new PantallaFicha(juego, z));
        }
    }

    @Override
    protected void alSoltar(float x, float y, int puntero) {
        Boton b = botonPresionado;
        if (b == null || !b.contiene(x, y)) return;
        if (b == volver) alAtras();
        else {
            for (int i = 0; i < chips.length; i++) {
                if (b == chips[i]) {
                    filtroCategoria = i == 0 ? null : (filtroCategoria == categorias[i - 1] ? null : categorias[i - 1]);
                    filtroGrupo = 0;
                    filtroPeriodo = 0;
                }
            }
        }
    }

    @Override
    protected void alAtras() { juego.irA(new PantallaMenu(juego)); }
}

package io.univalle.guardianes_demo.screens;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Align;
import io.univalle.guardianes_demo.Main;
import io.univalle.guardianes_demo.chemistry.CatalogoElementos;
import io.univalle.guardianes_demo.chemistry.ConfiguracionElectronica;
import io.univalle.guardianes_demo.chemistry.Elemento;
import io.univalle.guardianes_demo.entities.DibujoAtomo;
import io.univalle.guardianes_demo.missions.Pregunta;
import io.univalle.guardianes_demo.missions.RetoDominio;
import io.univalle.guardianes_demo.periodic.ClasificadorPeriodico;
import io.univalle.guardianes_demo.ui.Boton;
import io.univalle.guardianes_demo.ui.Estilo;
import io.univalle.guardianes_demo.ui.TecladoNumerico;

import java.util.List;

/**
 * Ficha interactiva de un elemento. Si está bloqueado, el estudiante lo descubre identificando su símbolo;
 * si está descubierto, puede dominarlo respondiendo tres preguntas calculadas con los datos del catálogo.
 */
public final class PantallaFicha extends PantallaBase {
    private enum Modo { INFO, SIMBOLO, DOMINIO }

    private final Elemento elemento;
    private final int[] capas;
    private final int neutrones;
    private final Boton volver, botonDominar, botonContinuar;
    private final Boton[] opcionesSimbolo = new Boton[3];
    private final Boton[] opcionesPregunta = new Boton[4];
    private int correctaSimbolo;
    private Modo modo;

    private List<Pregunta> preguntas;
    private int indicePregunta;
    private boolean acertada;
    private String retro = "";
    private boolean retroOk;
    private final TecladoNumerico teclado = new TecladoNumerico(1330, 150, 440, 540, 3);
    private int teclaPulsada = TecladoNumerico.NINGUNA;
    private final Color color = new Color();

    public PantallaFicha(Main juego, int z) {
        super(juego);
        elemento = juego.catalogo.porZ(z);
        capas = ConfiguracionElectronica.electronesPorCapa(z);
        neutrones = Math.max(0, elemento.masaRedondeada() - z);
        volver = crearBotonVolver();
        botonDominar = new Boton(760, 24, 560, 80, "DOMINAR ELEMENTO", Estilo.VERDE);
        botonContinuar = new Boton(800, 160, 500, 80, "CONTINUAR", Estilo.VERDE);
        for (int i = 0; i < 3; i++) opcionesSimbolo[i] = new Boton(800 + i * 340, 470, 300, 120, "", Estilo.AZUL);
        for (int i = 0; i < 4; i++) opcionesPregunta[i] = new Boton(800, 600 - i * 100, 980, 84, "", Estilo.AZUL);
        modo = juego.progreso.estaDescubierto(z) ? Modo.INFO : Modo.SIMBOLO;
        if (modo == Modo.SIMBOLO) prepararSimbolos();
    }

    private void prepararSimbolos() {
        correctaSimbolo = elemento.numeroAtomico % 3;
        int a = elemento.numeroAtomico % CatalogoElementos.TOTAL + 1;
        int b = (elemento.numeroAtomico + 3) % CatalogoElementos.TOTAL + 1;
        String[] distractores = {juego.catalogo.porZ(a).simbolo, juego.catalogo.porZ(b).simbolo};
        int k = 0;
        for (int i = 0; i < 3; i++) {
            opcionesSimbolo[i].texto = i == correctaSimbolo ? elemento.simbolo : distractores[k++];
            opcionesSimbolo[i].color = Estilo.AZUL;
        }
        acertada = false;
        retro = "";
    }

    private void iniciarDominio() {
        modo = Modo.DOMINIO;
        preguntas = RetoDominio.crear(elemento);
        indicePregunta = 0;
        prepararPregunta();
    }

    private void prepararPregunta() {
        acertada = false;
        retro = "";
        teclado.limpiar();
        Pregunta p = preguntas.get(indicePregunta);
        for (int i = 0; i < 4; i++) {
            opcionesPregunta[i].color = Estilo.AZUL;
            opcionesPregunta[i].texto = p.numerica ? "" : p.opciones[i];
            opcionesPregunta[i].habilitado = !p.numerica;
        }
    }

    @Override
    protected void actualizar(float dt) { }

    @Override
    protected void dibujar() {
        rec.rect(0, 0, Estilo.ANCHO, Estilo.ALTO, Estilo.FONDO);
        boolean conocido = juego.progreso.estaDescubierto(elemento.numeroAtomico);
        rec.panel(0, Estilo.ALTO - 120, Estilo.ANCHO, 120, Estilo.PANEL);
        rec.restaurarColor();
        rec.textoCentrado(rec.fL, conocido ? elemento.nombre.toUpperCase() : "ELEMENTO " + elemento.numeroAtomico,
                Estilo.ANCHO / 2f, Estilo.ALTO - 60, Estilo.BLANCO);
        volver.dibujar(rec, volver == botonPresionado);

        dibujarColumnaIzquierda(conocido);
        rec.panel(740, 130, 1130, 790, Estilo.PANEL);
        rec.restaurarColor();
        if (modo == Modo.INFO) dibujarInfo();
        else if (modo == Modo.SIMBOLO) dibujarRetoSimbolo();
        else dibujarDominio();
    }

    private void dibujarColumnaIzquierda(boolean conocido) {
        color.set(elemento.categoria.rgba());
        rec.panel(60, 660, 640, 250, color);
        rec.restaurarColor();
        rec.textoCentrado(rec.fXL, conocido ? elemento.simbolo : "?", 230, 785, Estilo.BLANCO);
        rec.texto(rec.fM, "Z = " + elemento.numeroAtomico, 400, 880, Estilo.BLANCO);
        if (conocido) {
            rec.texto(rec.fS, "Masa: " + elemento.masaTexto() + " u", 400, 820, Estilo.BLANCO);
            rec.textoEnvuelto(rec.fS, elemento.categoria.etiqueta(), 400, 770, 280, Estilo.BLANCO);
        } else {
            rec.texto(rec.fS, "Grupo " + elemento.grupoTexto() + "  ·  Período " + elemento.periodo, 400, 820, Estilo.BLANCO);
            rec.textoEnvuelto(rec.fS, elemento.categoria.etiqueta(), 400, 770, 280, Estilo.BLANCO);
        }
        if (conocido) {
            DibujoAtomo.dibujar(rec, 380, 365, elemento.numeroAtomico, neutrones, capas, tiempo, 52f, 250f);
            rec.textoCentrado(rec.fS, "Modelo: Z = " + elemento.numeroAtomico + "   A ≈ " + elemento.masaRedondeada(), 380, 100, Estilo.TEXTO_SUAVE);
        } else {
            rec.circulo(380, 365, 160, Estilo.PANEL);
            rec.restaurarColor();
            rec.textoEnvuelto(rec.fS, "Descubre este elemento para ver su átomo.", 250, 380, 260, Estilo.TEXTO_SUAVE, Align.center);
        }
    }

    private float fila(float y, String etiqueta, String valor) {
        rec.texto(rec.fS, etiqueta, 780, y, Estilo.TEXTO_SUAVE);
        float h = rec.textoEnvuelto(rec.fS, valor, 1130, y, 700, Estilo.BLANCO);
        return y - Math.max(h, 28f) - 12f;
    }

    private void dibujarInfo() {
        float y = 890;
        y = fila(y, "Número atómico", elemento.numeroAtomico + " (protones del núcleo)");
        y = fila(y, "Símbolo", elemento.simbolo);
        y = fila(y, "Masa atómica", elemento.masaTexto() + (elemento.masaEsNumeroMasico ? "  (número másico del isótopo más estable" + (elemento.datosPredichos() ? "; varía según la fuente)" : ")") : " u"));
        y = fila(y, "Grupo / Período", elemento.grupoTexto() + " / " + elemento.periodo);
        y = fila(y, "Familia", elemento.categoria.etiqueta());
        y = fila(y, "Estado (25 °C)", elemento.estadoNormal);
        y = fila(y, "Config. electrónica", elemento.configuracionAbreviada);
        y = fila(y, "Config. completa", elemento.configuracionCompleta);
        y = fila(y, "Electrones por capa", capasTexto());
        int valencia = ClasificadorPeriodico.electronesValencia(elemento);
        if (valencia >= 0) y = fila(y, "E. de valencia", Integer.toString(valencia));
        y = fila(y, "Propiedades", elemento.propiedades);
        y = fila(y, "Aplicaciones", elemento.aplicaciones);
        if (elemento.datosPredichos()) {
            fila(y, "Nota", "Se han producido muy pocos átomos: la clasificación y la configuración son predicciones.");
        }
        if (juego.progreso.estaDominado(elemento.numeroAtomico)) {
            rec.textoCentrado(rec.fM, "★ ELEMENTO DOMINADO ★", 1040, 64, Estilo.DORADO);
        } else {
            botonDominar.dibujar(rec, botonDominar == botonPresionado);
        }
    }

    private String capasTexto() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < capas.length; i++) {
            if (i > 0) sb.append("  ·  ");
            sb.append(capas[i]);
        }
        return sb.toString();
    }

    private void dibujarRetoSimbolo() {
        rec.texto(rec.fL, "ELEMENTO BLOQUEADO", 780, 890, Estilo.DORADO);
        rec.textoEnvuelto(rec.fS, "Este elemento se llama " + elemento.nombre + ", tiene número atómico " + elemento.numeroAtomico
                + ", está en el período " + elemento.periodo + " y pertenece a: " + elemento.categoria.etiqueta()
                + ". Para descubrirlo, elige su símbolo químico.", 780, 800, 1050, Estilo.BLANCO);
        rec.texto(rec.fM, "¿Cuál es su símbolo?", 780, 660, Estilo.CIAN);
        for (Boton b : opcionesSimbolo) b.dibujar(rec, b == botonPresionado, rec.fL);
        dibujarRetro(780, 440, 1050);
        if (acertada) botonContinuar.dibujar(rec, botonContinuar == botonPresionado);
    }

    private void dibujarRetro(float x, float yArriba, float ancho) {
        if (retro.isEmpty()) return;
        rec.textoEnvuelto(rec.fS, retro, x, yArriba, ancho, retroOk ? Estilo.VERDE_CLARO : Estilo.NARANJA);
    }

    private void dibujarDominio() {
        Pregunta p = preguntas.get(indicePregunta);
        rec.texto(rec.fM, "DOMINAR " + elemento.nombre.toUpperCase() + "  ·  Pregunta " + (indicePregunta + 1) + " de " + preguntas.size(), 780, 890, Estilo.DORADO);
        float h = rec.textoEnvuelto(rec.fM, p.enunciado, 780, 820, p.numerica ? 520 : 1040, Estilo.BLANCO);
        if (p.numerica) {
            rec.panel(790, 540, 300, 100, Estilo.FONDO);
            rec.restaurarColor();
            rec.textoCentrado(rec.fXL, teclado.vacio() ? "_" : teclado.texto(), 940, 590, Estilo.CIAN);
            teclado.dibujar(rec, teclaPulsada);
            dibujarRetro(780, 500, 520);
        } else {
            for (Boton b : opcionesPregunta) b.dibujar(rec, b == botonPresionado, rec.fS);
            dibujarRetro(780, 280, 1040);
        }
        if (acertada) botonContinuar.dibujar(rec, botonContinuar == botonPresionado);
    }

    // ---------------- Entrada ----------------
    @Override
    protected void alTocar(float x, float y, int puntero) {
        botonPresionado = null;
        if (volver.contiene(x, y)) botonPresionado = volver;
        if (modo == Modo.INFO) {
            if (!juego.progreso.estaDominado(elemento.numeroAtomico) && botonDominar.contiene(x, y)) botonPresionado = botonDominar;
        } else if (modo == Modo.SIMBOLO) {
            if (acertada) {
                if (botonContinuar.contiene(x, y)) botonPresionado = botonContinuar;
            } else {
                for (int i = 0; i < 3; i++) if (opcionesSimbolo[i].contiene(x, y)) elegirSimbolo(i);
            }
        } else {
            Pregunta p = preguntas.get(indicePregunta);
            if (acertada) {
                if (botonContinuar.contiene(x, y)) botonPresionado = botonContinuar;
            } else if (p.numerica) {
                teclaPulsada = teclado.toque(x, y);
                if (teclaPulsada == TecladoNumerico.ACEPTAR) responderNumerica();
                if (teclaPulsada != TecladoNumerico.NINGUNA) sonido("toque");
            } else {
                for (int i = 0; i < 4; i++) if (opcionesPregunta[i].contiene(x, y)) elegirOpcion(i);
            }
        }
        if (botonPresionado != null) sonido("toque");
    }

    private void elegirSimbolo(int i) {
        if (i == correctaSimbolo) {
            acertada = true;
            retroOk = true;
            opcionesSimbolo[i].color = Estilo.VERDE;
            retro = "¡Correcto! " + elemento.simbolo + " es el símbolo de " + elemento.nombre + ". Elemento descubierto.";
            if (juego.progreso.descubrir(elemento.numeroAtomico)) {
                juego.progreso.sumarExperiencia(10);
                juego.progreso.sumarMonedas(5);
            }
            juego.particulas.explosion(960, 540, 40, Estilo.CIAN, 520f, 12f);
            sonido("descubrir");
        } else {
            retroOk = false;
            opcionesSimbolo[i].color = Estilo.ROJO;
            Elemento otro = juego.catalogo.porSimbolo(opcionesSimbolo[i].texto);
            retro = opcionesSimbolo[i].texto + " es el símbolo de " + (otro != null ? otro.nombre : "otro elemento")
                    + ", no de " + elemento.nombre + ". Inténtalo de nuevo.";
            sonido("error");
        }
    }

    private void responderNumerica() {
        if (teclado.vacio()) return;
        Pregunta p = preguntas.get(indicePregunta);
        int valor = teclado.valor();
        if (p.esCorrecta(valor)) {
            acertada = true;
            retroOk = true;
            retro = "¡Correcto! " + p.explicacion;
            sonido("acierto");
        } else {
            retroOk = false;
            retro = p.retroalimentacionError(valor);
            teclado.limpiar();
            sonido("error");
        }
    }

    private void elegirOpcion(int i) {
        Pregunta p = preguntas.get(indicePregunta);
        if (p.esCorrecta(i)) {
            acertada = true;
            retroOk = true;
            opcionesPregunta[i].color = Estilo.VERDE;
            retro = "¡Correcto! " + p.explicacion;
            sonido("acierto");
        } else {
            retroOk = false;
            opcionesPregunta[i].color = Estilo.ROJO;
            retro = p.retroalimentacionError(i);
            sonido("error");
        }
    }

    @Override
    protected void alSoltar(float x, float y, int puntero) {
        teclaPulsada = TecladoNumerico.NINGUNA;
        Boton b = botonPresionado;
        if (b == null || !b.contiene(x, y)) return;
        if (b == volver) alAtras();
        else if (b == botonDominar) iniciarDominio();
        else if (b == botonContinuar) continuar();
    }

    private void continuar() {
        if (modo == Modo.SIMBOLO) {
            modo = Modo.INFO;
            return;
        }
        indicePregunta++;
        if (indicePregunta >= preguntas.size()) {
            if (juego.progreso.dominar(elemento.numeroAtomico)) {
                juego.progreso.sumarExperiencia(30);
                juego.progreso.sumarMonedas(10);
            }
            juego.particulas.celebracion(1000, 400, 70);
            sonido("victoria");
            modo = Modo.INFO;
        } else {
            prepararPregunta();
        }
    }

    @Override
    protected boolean alTeclaAbajo(int tecla) {
        if (modo != Modo.DOMINIO || acertada || !preguntas.get(indicePregunta).numerica) return false;
        if (tecla >= Input.Keys.NUM_0 && tecla <= Input.Keys.NUM_9) teclado.escribirDigito(tecla - Input.Keys.NUM_0);
        else if (tecla >= Input.Keys.NUMPAD_0 && tecla <= Input.Keys.NUMPAD_9) teclado.escribirDigito(tecla - Input.Keys.NUMPAD_0);
        else if (tecla == Input.Keys.BACKSPACE) teclado.borrar();
        else if (tecla == Input.Keys.ENTER) responderNumerica();
        else return false;
        return true;
    }

    @Override
    protected void alAtras() {
        if (modo == Modo.DOMINIO) modo = Modo.INFO;
        else juego.irA(new PantallaTabla(juego));
    }
}

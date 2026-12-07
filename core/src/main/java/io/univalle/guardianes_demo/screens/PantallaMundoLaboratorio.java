package io.univalle.guardianes_demo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Align;
import io.univalle.guardianes_demo.Main;
import io.univalle.guardianes_demo.animations.AnimacionZorro;
import io.univalle.guardianes_demo.chemistry.CatalogoElementos;
import io.univalle.guardianes_demo.chemistry.Elemento;
import io.univalle.guardianes_demo.input.ControlManos;
import io.univalle.guardianes_demo.input.GestureInput;
import io.univalle.guardianes_demo.missions.ContenidoMundo1;
import io.univalle.guardianes_demo.ui.Boton;
import io.univalle.guardianes_demo.ui.Estilo;

/**
 * MUNDO 1: EL LABORATORIO HA PERDIDO SUS ELEMENTOS.
 * Experimentación: el zorro recupera cuatro cristales caminando y saltando; el quinto (Oro) está en una vitrina
 * y solo se alcanza con el brazo mecánico, controlado con botones o con movimientos de las manos (cámara opcional).
 */
public final class PantallaMundoLaboratorio extends PantallaMision {
    private enum Fase { JUGANDO, SIMBOLO, FICHA, FIN }

    private static final float SUELO = 150f, GRAVEDAD = 2300f, VEL_SALTO = 950f, VEL_ZORRO = 430f, ALTURA_ZORRO = 210f;
    private static final float RIEL_Y = 900f, GARRA_MIN_Y = 880f, GARRA_MAX_Y = 640f;
    private static final float VITRINA_X = 1530f, VITRINA_ANCHO = 230f;
    // Posiciones de los cristales (centro) y banco donde descansan
    private static final float[] CX = {300f, 735f, 1010f, 1190f, 1645f};
    private static final float[] CY = {235f, 400f, 235f, 540f, 655f};
    private static final Rectangle BANCO1 = new Rectangle(560, 300, 350, 34);
    private static final Rectangle BANCO2 = new Rectangle(1020, 440, 350, 34);

    private final CatalogoElementos catalogo;
    private final AnimacionZorro zorro;
    private final boolean[] recogido = new boolean[5];
    private final boolean[] aprendido = new boolean[5];
    private final Elemento[] elementos = new Elemento[5];

    // zorro
    private float zx = 220f, zy = SUELO, zvy;
    private boolean enSuelo = true, derecha = true;
    // brazo mecánico
    private float carroX = 300f, garraL = 0f;
    private boolean pulsIzq, pulsDer, pulsSalto, pulsBIzq, pulsBDer, pulsBArr, pulsBAba;

    private final Rectangle btnIzq = new Rectangle(30, 40, 150, 150), btnDer = new Rectangle(210, 40, 150, 150),
            btnSalto = new Rectangle(1730, 40, 160, 160),
            brIzq = new Rectangle(1170, 100, 130, 130), brDer = new Rectangle(1450, 100, 130, 130),
            brArr = new Rectangle(1310, 190, 130, 130), brAba = new Rectangle(1310, 20, 130, 130);

    // Experiencia educativa al encontrar un cristal
    private Fase fase = Fase.JUGANDO;
    private int activo = -1;
    private final Boton[] opcionesSimbolo = new Boton[3];
    private final Boton botonSeguir = new Boton(760, 240, 400, 84, "CONTINUAR", Estilo.VERDE);
    private int correctaSimbolo;
    private String retro = "";
    private boolean retroOk;
    private float temporizador;
    private final Color tmp = new Color();
    private final Color vidrio = new Color(0.55f, 0.90f, 1f, 0.22f);
    private final Color metal = new Color(0.20f, 0.27f, 0.38f, 1f);
    private final Color metalClaro = new Color(0.42f, 0.54f, 0.70f, 1f);

    public PantallaMundoLaboratorio(Main juego) {
        super(juego, new ContenidoMundo1(juego.catalogo));
        catalogo = juego.catalogo;
        zorro = new AnimacionZorro(rec);
        for (int i = 0; i < 5; i++) elementos[i] = catalogo.porZ(ContenidoMundo1.Z_ELEMENTOS[i]);
        for (int i = 0; i < 3; i++) opcionesSimbolo[i] = new Boton(520 + i * 300, 480, 270, 110, "", Estilo.AZUL);
    }

    @Override protected boolean usaCamara() { return true; }

    @Override protected PantallaBase siguientePantalla() { return new PantallaMundoAtomico(juego); }

    @Override protected PantallaBase reiniciarMision() { return new PantallaMundoLaboratorio(juego); }

    @Override protected void iniciarExperimentacion() { fase = Fase.JUGANDO; }

    // ---------------- Actualización ----------------
    @Override
    protected void actualizarExperimentacion(float dt) {
        zorro.actualizar(dt);
        if (fase == Fase.FIN) {
            temporizador -= dt;
            if (temporizador <= 0f) terminarExperimentacion();
            return;
        }
        if (fase != Fase.JUGANDO) return;
        leerBotones();
        moverZorro(dt);
        moverBrazo(dt);
        revisarCristales();
    }

    private void leerBotones() {
        Input in = Gdx.input;
        pulsIzq = mantenido(btnIzq) || in.isKeyPressed(Input.Keys.LEFT) || in.isKeyPressed(Input.Keys.A);
        pulsDer = mantenido(btnDer) || in.isKeyPressed(Input.Keys.RIGHT) || in.isKeyPressed(Input.Keys.D);
        pulsSalto = mantenido(btnSalto) || in.isKeyPressed(Input.Keys.SPACE) || in.isKeyPressed(Input.Keys.UP) || in.isKeyPressed(Input.Keys.W);
        pulsBIzq = mantenido(brIzq) || in.isKeyPressed(Input.Keys.J);
        pulsBDer = mantenido(brDer) || in.isKeyPressed(Input.Keys.L);
        pulsBArr = mantenido(brArr) || in.isKeyPressed(Input.Keys.I);
        pulsBAba = mantenido(brAba) || in.isKeyPressed(Input.Keys.K);
    }

    private void moverZorro(float dt) {
        float dir = (pulsDer ? 1f : 0f) - (pulsIzq ? 1f : 0f);
        float yAnterior = zy;
        zx = MathUtils.clamp(zx + dir * VEL_ZORRO * dt, 60f, 1860f);
        if (dir != 0f) derecha = dir > 0f;
        if (pulsSalto && enSuelo) {
            zvy = VEL_SALTO;
            enSuelo = false;
            sonido("salto");
        }
        zvy -= GRAVEDAD * dt;
        zy += zvy * dt;
        enSuelo = false;
        if (zy <= SUELO) {
            zy = SUELO;
            zvy = 0f;
            enSuelo = true;
        } else if (zvy <= 0f) {
            if (aterriza(BANCO1, yAnterior) || aterriza(BANCO2, yAnterior)) {
                enSuelo = true;
            }
        }
        if (!zorro.ocupadoDescubriendo()) {
            if (!enSuelo) zorro.establecer(AnimacionZorro.Estado.SALTAR);
            else if (dir != 0f) zorro.establecer(AnimacionZorro.Estado.CAMINAR);
            else zorro.establecer(AnimacionZorro.Estado.QUIETO);
        }
    }

    private boolean aterriza(Rectangle banco, float yAnterior) {
        float tope = banco.y + banco.height;
        if (zx > banco.x - 20f && zx < banco.x + banco.width + 20f && yAnterior >= tope - 2f && zy <= tope) {
            zy = tope;
            zvy = 0f;
            return true;
        }
        return false;
    }

    private void moverBrazo(float dt) {
        float lateral = (pulsBDer ? 1f : 0f) - (pulsBIzq ? 1f : 0f);
        float vertical = (pulsBAba ? 1f : 0f) - (pulsBArr ? 1f : 0f);
        GestureInput g = juego.gestos;
        if (juego.progreso.usarCamara() && g.estado() == GestureInput.Estado.ACTIVO) {
            ControlManos c = g.controlActual();
            if (c.utilizable()) {
                if (lateral == 0f && c.lateral != ControlManos.ZonaLateral.CENTRO) lateral = c.lateralNormalizado;
                if (vertical == 0f) {
                    if (c.altura == ControlManos.ZonaAltura.ARRIBA) vertical = -1f;
                    else if (c.altura == ControlManos.ZonaAltura.ABAJO) vertical = 1f;
                }
            }
        }
        carroX = MathUtils.clamp(carroX + lateral * 380f * dt, 160f, 1800f);
        garraL = MathUtils.clamp(garraL + vertical * 0.7f * dt, 0f, 1f);
    }

    private float garraY() { return GARRA_MIN_Y + (GARRA_MAX_Y - GARRA_MIN_Y) * garraL; }

    private void revisarCristales() {
        for (int i = 0; i < 5; i++) {
            if (recogido[i]) continue;
            boolean alcanzado;
            if (i == 4) alcanzado = Math.abs(carroX - CX[i]) < 55f && Math.abs(garraY() - CY[i]) < 50f;
            else alcanzado = Math.abs(zx - CX[i]) < 85f && Math.abs((zy + 100f) - CY[i]) < 110f;
            if (alcanzado) {
                recogido[i] = true;
                activo = i;
                iniciarExperiencia(i);
                return;
            }
        }
    }

    private void iniciarExperiencia(int i) {
        fase = Fase.SIMBOLO;
        retro = "";
        retroOk = false;
        Elemento e = elementos[i];
        correctaSimbolo = e.numeroAtomico % 3;
        int a = e.numeroAtomico % CatalogoElementos.TOTAL + 1;
        int b = (e.numeroAtomico + 7) % CatalogoElementos.TOTAL + 1;
        String[] d = {catalogo.porZ(a).simbolo, catalogo.porZ(b).simbolo};
        int k = 0;
        for (int j = 0; j < 3; j++) {
            opcionesSimbolo[j].texto = j == correctaSimbolo ? e.simbolo : d[k++];
            opcionesSimbolo[j].color = Estilo.AZUL;
        }
        zorro.establecer(AnimacionZorro.Estado.DESCUBRIR);
        juego.particulas.explosion(CX[i], CY[i], 36, Color.GOLD, 520f, 12f);
        sonido("descubrir");
    }

    // ---------------- Dibujo ----------------
    @Override
    protected void dibujarExperimentacion() {
        dibujarFondoLaboratorio(0.12f);
        rec.rect(0, 0, Estilo.ANCHO, SUELO - 8, Estilo.PANEL);
        rec.rect(0, SUELO - 8, Estilo.ANCHO, 8, metalClaro);
        rec.restaurarColor();
        rec.batch.draw(rec.caja, 90, SUELO - 6, 130, 130);
        rec.batch.draw(rec.barril, 1330, SUELO - 6, 120, 140);
        dibujarBanco(BANCO1);
        dibujarBanco(BANCO2);
        dibujarVitrina();
        dibujarBrazo();
        for (int i = 0; i < 5; i++) dibujarCristal(i);
        zorro.dibujar(zx, zy, ALTURA_ZORRO, derecha);
        dibujarControles();
        dibujarHud();
        if (fase == Fase.SIMBOLO || fase == Fase.FICHA) dibujarExperiencia();
        if (fase == Fase.FIN) {
            rec.panel(560, 460, 800, 140, Estilo.PANEL);
            rec.restaurarColor();
            rec.textoCentrado(rec.fL, "¡Laboratorio recuperado!", 960, 530, Estilo.DORADO);
        }
    }

    private void dibujarBanco(Rectangle b) {
        rec.panel(b.x, b.y, b.width, b.height, metalClaro);
        rec.panel(b.x + 20, SUELO - 4, 26, b.y - SUELO + 8, metal);
        rec.panel(b.x + b.width - 46, SUELO - 4, 26, b.y - SUELO + 8, metal);
        rec.restaurarColor();
    }

    private void dibujarVitrina() {
        rec.panel(VITRINA_X + 20, SUELO - 4, VITRINA_ANCHO - 40, 380, metal);
        rec.panel(VITRINA_X, 520, VITRINA_ANCHO, 18, metalClaro);
        rec.panel(VITRINA_X, 520, 16, 250, metalClaro);
        rec.panel(VITRINA_X + VITRINA_ANCHO - 16, 520, 16, 250, metalClaro);
        rec.rect(VITRINA_X + 16, 538, VITRINA_ANCHO - 32, 232, vidrio);
        rec.restaurarColor();
        rec.textoCentrado(rec.fS, "VITRINA", VITRINA_X + VITRINA_ANCHO / 2f, 480, Estilo.TEXTO_SUAVE);
    }

    private void dibujarBrazo() {
        rec.rect(150, RIEL_Y, 1680, 14, metalClaro);
        rec.panel(carroX - 50, RIEL_Y - 14, 100, 44, metal);
        float gy = garraY();
        rec.rect(carroX - 3, gy + 20, 6, RIEL_Y - gy - 14, Estilo.TEXTO_SUAVE);
        rec.panel(carroX - 30, gy, 60, 26, metalClaro);
        float abre = recogido[4] ? 0f : 14f;
        rec.linea(carroX - 26, gy + 2, carroX - 26 - abre * 0.4f, gy - 34, 8, Estilo.NARANJA);
        rec.linea(carroX + 26, gy + 2, carroX + 26 + abre * 0.4f, gy - 34, 8, Estilo.NARANJA);
        rec.restaurarColor();
    }

    private void dibujarCristal(int i) {
        if (recogido[i] && !aprendido[i]) return;
        float flota = MathUtils.sin(tiempo * 2.6f + i) * 7f;
        float x = CX[i], y = CY[i] + flota;
        tmp.set(elementos[i].categoria.rgba());
        float brillo = 0.5f + 0.2f * MathUtils.sin(tiempo * 4f + i);
        rec.circulo(x, y, 70f, tmp, brillo * 0.45f);
        rec.cuadradoGirado(x, y, 52f, 45f + tiempo * 20f, tmp);
        rec.cuadradoGirado(x, y, 30f, 45f + tiempo * 20f, Estilo.BLANCO);
        rec.restaurarColor();
        rec.textoCentrado(rec.fM, aprendido[i] ? elementos[i].simbolo : "?", x, y + 74f, Estilo.BLANCO);
    }

    private void dibujarControles() {
        rec.restaurarColor();
        flecha(btnIzq, rec.flechaIzq, rec.flechaIzqAct, pulsIzq);
        flecha(btnDer, rec.flechaDer, rec.flechaDerAct, pulsDer);
        flecha(btnSalto, rec.flechaArr, rec.flechaArrAct, pulsSalto);
        flecha(brIzq, rec.flechaIzq, rec.flechaIzqAct, pulsBIzq);
        flecha(brDer, rec.flechaDer, rec.flechaDerAct, pulsBDer);
        flecha(brArr, rec.flechaArr, rec.flechaArrAct, pulsBArr);
        flecha(brAba, rec.flechaAba, rec.flechaAbaAct, pulsBAba);
        rec.textoCentrado(rec.fS, "ZORRO", 195, 215, Estilo.TEXTO_SUAVE);
        rec.textoCentrado(rec.fS, "SALTAR", 1810, 225, Estilo.TEXTO_SUAVE);
        rec.textoCentrado(rec.fS, "BRAZO MECÁNICO", 1375, 340, Estilo.CIAN);
    }

    private void flecha(Rectangle r, TextureRegion normal, TextureRegion activo, boolean pulsado) {
        rec.batch.setColor(1f, 1f, 1f, pulsado ? 1f : 0.85f);
        rec.batch.draw(pulsado ? activo : normal, r.x, r.y, r.width, r.height);
        rec.restaurarColor();
    }

    private void dibujarHud() {
        int hechos = 0;
        for (boolean a : aprendido) if (a) hechos++;
        rec.panel(24, 910, 640, 70, Estilo.PANEL);
        rec.restaurarColor();
        rec.texto(rec.fS, "Elementos recuperados: " + hechos + "/5", 44, 962, Estilo.BLANCO);
        for (int i = 0; i < 5; i++) {
            rec.circulo(470 + i * 36, 945, 14, aprendido[i] ? elementoColor(i) : Estilo.GRIS);
        }
        rec.restaurarColor();
        rec.panel(24, 820, 900, 80, Estilo.PANEL);
        rec.restaurarColor();
        rec.textoEnvuelto(rec.fS, "Recorre el laboratorio y salta a los bancos. El Oro está en la vitrina: ¡usa el brazo mecánico!", 44, 888, 860, Estilo.TEXTO_SUAVE);
        if (juego.progreso.usarCamara()) {
            GestureInput g = juego.gestos;
            ControlManos c = g.controlActual();
            String estado = g.estado() != GestureInput.Estado.ACTIVO ? g.mensajeEstado()
                    : !c.personaDetectada ? "Cámara activa: no te veo, colócate frente a la cámara"
                    : !c.manosDetectadas ? "Cámara activa: muestra tus manos" : "Cámara activa: " + c.altura + " · " + c.lateral;
            rec.panel(1060, 840, 800, 60, Estilo.PANEL);
            rec.restaurarColor();
            rec.textoDerecha(rec.fS, estado, 1840, 886, Estilo.CIAN);
        }
    }

    private final Color[] coloresCache = new Color[5];

    private Color elementoColor(int i) {
        if (coloresCache[i] == null) coloresCache[i] = new Color(elementos[i].categoria.rgba());
        return coloresCache[i];
    }

    private void dibujarExperiencia() {
        Elemento e = elementos[activo];
        rec.rect(0, 0, Estilo.ANCHO, Estilo.ALTO, Estilo.VELO);
        rec.panel(300, 180, 1320, 700, Estilo.PANEL);
        rec.restaurarColor();
        tmp.set(e.categoria.rgba());
        rec.circulo(470, 700, 90, tmp, 0.4f);
        rec.cuadradoGirado(470, 700, 80f, 45f + tiempo * 25f, tmp);
        rec.restaurarColor();
        if (fase == Fase.SIMBOLO) {
            rec.texto(rec.fL, "¡Encontraste un cristal!", 620, 840, Estilo.DORADO);
            rec.textoEnvuelto(rec.fM, "Es el elemento número " + e.numeroAtomico + ": " + e.nombre + ". Pertenece a: " + e.categoria.etiqueta()
                    + ". Elige su símbolo químico.", 620, 760, 940, Estilo.BLANCO);
            for (Boton b : opcionesSimbolo) b.dibujar(rec, b == botonPresionado, rec.fL);
            if (!retro.isEmpty()) rec.textoEnvuelto(rec.fS, retro, 520, 440, 1000, retroOk ? Estilo.VERDE_CLARO : Estilo.NARANJA);
        } else {
            rec.texto(rec.fL, e.nombre.toUpperCase() + " (" + e.simbolo + ")", 620, 840, Estilo.DORADO);
            float y = 760;
            y -= rec.textoEnvuelto(rec.fS, "Número atómico: " + e.numeroAtomico + "   ·   Masa atómica: " + e.masaTexto() + "   ·   Grupo " + e.grupoTexto() + ", período " + e.periodo, 620, y, 940, Estilo.BLANCO) + 18;
            y -= rec.textoEnvuelto(rec.fS, "Familia: " + e.categoria.etiqueta() + "   ·   Estado: " + e.estadoNormal, 620, y, 940, Estilo.BLANCO) + 18;
            y -= rec.textoEnvuelto(rec.fS, e.propiedades, 620, y, 940, Estilo.TEXTO_SUAVE) + 18;
            rec.textoEnvuelto(rec.fS, "Se usa en: " + e.aplicaciones, 620, y, 940, Estilo.CIAN);
            botonSeguir.dibujar(rec, botonSeguir == botonPresionado);
        }
    }

    // ---------------- Entrada ----------------
    @Override
    protected void tocarExperimentacion(float x, float y, int puntero) {
        botonPresionado = null;
        if (fase == Fase.SIMBOLO && !retroOk) {
            for (int i = 0; i < 3; i++) if (opcionesSimbolo[i].contiene(x, y)) elegirSimbolo(i);
        } else if (fase == Fase.SIMBOLO || fase == Fase.FICHA) {
            if (botonSeguir.contiene(x, y) && fase == Fase.FICHA) botonPresionado = botonSeguir;
        }
    }

    private void elegirSimbolo(int i) {
        Elemento e = elementos[activo];
        if (i == correctaSimbolo) {
            retroOk = true;
            opcionesSimbolo[i].color = Estilo.VERDE;
            retro = "¡Correcto! " + e.simbolo + " es el símbolo de " + e.nombre + ".";
            aprendido[activo] = true;
            if (juego.progreso.descubrir(e.numeroAtomico)) {
                juego.progreso.sumarExperiencia(10);
                juego.progreso.sumarMonedas(5);
            }
            sonido("acierto");
            juego.particulas.explosion(960, 500, 30, Estilo.VERDE, 420f, 10f);
            fase = Fase.FICHA;
        } else {
            opcionesSimbolo[i].color = Estilo.ROJO;
            Elemento otro = catalogo.porSimbolo(opcionesSimbolo[i].texto);
            retro = opcionesSimbolo[i].texto + " es el símbolo de " + (otro != null ? otro.nombre : "otro elemento")
                    + ", no de " + e.nombre + ". Inténtalo otra vez.";
            sonido("error");
        }
    }

    @Override
    protected void soltarExperimentacion(float x, float y, int puntero) {
        Boton b = botonPresionado;
        if (b == botonSeguir && b != null && b.contiene(x, y)) {
            int hechos = 0;
            for (boolean a : aprendido) if (a) hechos++;
            if (hechos == 5) {
                fase = Fase.FIN;
                temporizador = 1.8f;
                zorro.establecer(AnimacionZorro.Estado.CELEBRAR);
                juego.particulas.celebracion(960, 300, 100);
                sonido("victoria");
            } else {
                fase = Fase.JUGANDO;
                zorro.establecer(AnimacionZorro.Estado.QUIETO);
            }
        }
    }
}

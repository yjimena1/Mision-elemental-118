package io.univalle.guardianes_demo.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;

/**
 * Carga y conserva todas las texturas, fuentes y animaciones. Incluye utilidades de dibujo
 * (rectángulos, círculos, paneles redondeados y texto) que reutilizan objetos para no generar basura por fotograma.
 */
public final class Recursos implements Disposable {
    public final SpriteBatch batch = new SpriteBatch();
    public final BitmapFont fS, fM, fL, fXL;
    public final TextureRegion px, circulo;
    public final NinePatch panel;
    public final TextureRegion fondoLaboratorio;
    public final TextureRegion logo;
    public final TextureRegion flechaIzq, flechaIzqAct, flechaDer, flechaDerAct, flechaArr, flechaArrAct, flechaAba, flechaAbaAct;
    public final TextureRegion caja, barril;
    public final Animation<TextureRegion> zorroCaminar, zorroSaltar, zorroDescubrir;
    public final TextureRegion zorroQuieto;

    private final Array<Texture> texturas = new Array<>();
    private final Array<BitmapFont> fuentes = new Array<>();
    private final GlyphLayout layout = new GlyphLayout();
    private final Color tmp = new Color();

    public Recursos() {
        fS = cargarFuente("fonts/fuente-s.fnt");
        fM = cargarFuente("fonts/fuente-m.fnt");
        fL = cargarFuente("fonts/fuente-l.fnt");
        fXL = cargarFuente("fonts/fuente-xl.fnt");

        Pixmap pm = new Pixmap(2, 2, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        px = new TextureRegion(registrar(new Texture(pm)));
        pm.dispose();
        circulo = new TextureRegion(registrar(crearCirculo(128)));
        panel = new NinePatch(new TextureRegion(registrar(crearRectanguloRedondeado(64, 20))), 22, 22, 22, 22);

        fondoLaboratorio = region("backgrounds/laboratorio.png");
        flechaIzq = region("buttons/Izquierda.png");
        flechaIzqAct = region("buttons/iActivo.png");
        flechaDer = region("buttons/derecha.png");
        flechaDerAct = region("buttons/dActivo.png");
        flechaArr = region("buttons/arriba.png");
        flechaArrAct = region("buttons/AActivo.png");
        flechaAba = region("buttons/abajo.png");
        flechaAbaAct = region("buttons/abActivo.png");
        caja = region("blocks/caja.png");
        barril = region("blocks/barril.png");
        logo = region("backgrounds/logo.png");

        String base = "characters/player/guardian/";
        Array<TextureRegion> caminar = new Array<>();
        for (int i = 1; i <= 4; i++) caminar.add(region(base + "walk/caminar" + i + ".png"));
        zorroCaminar = new Animation<>(0.13f, caminar, Animation.PlayMode.LOOP);
        Array<TextureRegion> saltar = new Array<>();
        for (int i = 1; i <= 3; i++) saltar.add(region(base + "jump/saltar" + i + ".png"));
        zorroSaltar = new Animation<>(0.12f, saltar, Animation.PlayMode.LOOP);
        Array<TextureRegion> descubrir = new Array<>();
        for (int i = 1; i <= 3; i++) descubrir.add(region(base + "crouch/agachar" + i + ".png"));
        zorroDescubrir = new Animation<>(0.28f, descubrir, Animation.PlayMode.NORMAL);
        zorroQuieto = caminar.get(0);
    }

    private Texture registrar(Texture t) {
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        texturas.add(t);
        return t;
    }

    private TextureRegion region(String ruta) {
        return new TextureRegion(registrar(new Texture(Gdx.files.internal(ruta))));
    }

    private BitmapFont cargarFuente(String ruta) {
        BitmapFont f = new BitmapFont(Gdx.files.internal(ruta));
        f.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        fuentes.add(f);
        return f;
    }

    private static Texture crearCirculo(int tam) {
        Pixmap pm = new Pixmap(tam, tam, Pixmap.Format.RGBA8888);
        float c = (tam - 1) / 2f;
        for (int y = 0; y < tam; y++) {
            for (int x = 0; x < tam; x++) {
                float d = (float) Math.sqrt((x - c) * (x - c) + (y - c) * (y - c));
                float a = Math.max(0f, Math.min(1f, c + 0.5f - d));
                pm.drawPixel(x, y, Color.rgba8888(1f, 1f, 1f, a));
            }
        }
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    private static Texture crearRectanguloRedondeado(int tam, int radio) {
        Pixmap pm = new Pixmap(tam, tam, Pixmap.Format.RGBA8888);
        for (int y = 0; y < tam; y++) {
            for (int x = 0; x < tam; x++) {
                float dx = Math.max(Math.max(radio - x - 0.5f, x + 0.5f - (tam - radio)), 0f);
                float dy = Math.max(Math.max(radio - y - 0.5f, y + 0.5f - (tam - radio)), 0f);
                float d = (float) Math.sqrt(dx * dx + dy * dy);
                float a = Math.max(0f, Math.min(1f, radio - d + 0.5f));
                pm.drawPixel(x, y, Color.rgba8888(1f, 1f, 1f, a));
            }
        }
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    // ---------------- Dibujo de formas ----------------
    public void rect(float x, float y, float w, float h, Color c) {
        batch.setColor(c);
        batch.draw(px, x, y, w, h);
    }

    public void rect(float x, float y, float w, float h, Color c, float alfa) {
        batch.setColor(c.r, c.g, c.b, c.a * alfa);
        batch.draw(px, x, y, w, h);
    }

    public void circulo(float cx, float cy, float r, Color c) {
        batch.setColor(c);
        batch.draw(circulo, cx - r, cy - r, r * 2f, r * 2f);
    }

    public void circulo(float cx, float cy, float r, Color c, float alfa) {
        batch.setColor(c.r, c.g, c.b, c.a * alfa);
        batch.draw(circulo, cx - r, cy - r, r * 2f, r * 2f);
    }

    public void panel(float x, float y, float w, float h, Color c) {
        batch.setColor(c);
        panel.draw(batch, x, y, w, h);
    }

    /** Línea con grosor, dibujada con la textura de píxel rotada. */
    public void linea(float x1, float y1, float x2, float y2, float grosor, Color c) {
        float dx = x2 - x1, dy = y2 - y1;
        float largo = (float) Math.sqrt(dx * dx + dy * dy);
        float angulo = (float) Math.toDegrees(Math.atan2(dy, dx));
        batch.setColor(c);
        batch.draw(px, x1, y1 - grosor / 2f, 0f, grosor / 2f, largo, grosor, 1f, 1f, angulo);
    }

    /** Cuadrado girado (cristales). */
    public void cuadradoGirado(float cx, float cy, float lado, float grados, Color c) {
        batch.setColor(c);
        batch.draw(px, cx - lado / 2f, cy - lado / 2f, lado / 2f, lado / 2f, lado, lado, 1f, 1f, grados);
    }

    public void restaurarColor() { batch.setColor(Color.WHITE); }

    // ---------------- Texto (y = borde superior del texto) ----------------
    public void texto(BitmapFont f, String s, float x, float yArriba, Color c) {
        f.setColor(c);
        f.draw(batch, s, x, yArriba);
    }

    public void textoCentrado(BitmapFont f, String s, float cx, float cy, Color c) {
        layout.setText(f, s);
        f.setColor(c);
        f.draw(batch, s, cx - layout.width / 2f, cy + layout.height / 2f);
    }

    public void textoDerecha(BitmapFont f, String s, float xDerecha, float yArriba, Color c) {
        layout.setText(f, s);
        f.setColor(c);
        f.draw(batch, s, xDerecha - layout.width, yArriba);
    }

    /** Dibuja texto con ajuste de línea dentro de {@code ancho}; devuelve la altura usada. */
    public float textoEnvuelto(BitmapFont f, String s, float x, float yArriba, float ancho, Color c, int alineacion) {
        tmp.set(c);
        layout.setText(f, s, tmp, ancho, alineacion, true);
        f.draw(batch, layout, x, yArriba);
        return layout.height;
    }

    public float textoEnvuelto(BitmapFont f, String s, float x, float yArriba, float ancho, Color c) {
        return textoEnvuelto(f, s, x, yArriba, ancho, c, Align.left);
    }

    /** Texto con ajuste de línea que muestra solo los primeros {@code fin} caracteres (efecto de máquina de escribir sin crear cadenas). */
    public void textoParcial(BitmapFont f, String s, int fin, float x, float yArriba, float ancho, Color c) {
        f.setColor(c);
        f.draw(batch, s, x, yArriba, 0, Math.min(fin, s.length()), ancho, Align.left, true);
    }

    public float anchoTexto(BitmapFont f, String s) {
        layout.setText(f, s);
        return layout.width;
    }

    public float alturaEnvuelta(BitmapFont f, String s, float ancho) {
        layout.setText(f, s, Color.WHITE, ancho, Align.left, true);
        return layout.height;
    }

    @Override
    public void dispose() {
        batch.dispose();
        for (BitmapFont f : fuentes) f.dispose();
        for (Texture t : texturas) t.dispose();
    }
}

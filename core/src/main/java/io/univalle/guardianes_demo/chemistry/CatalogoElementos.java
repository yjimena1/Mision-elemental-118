package io.univalle.guardianes_demo.chemistry;

import com.badlogic.gdx.files.FileHandle;

/** Catálogo de los 118 elementos, cargado desde assets/data/elementos.csv (UTF-8, separador "|"). */
public final class CatalogoElementos {
    public static final int TOTAL = 118;
    public static final String RUTA = "data/elementos.csv";

    private final Elemento[] elementos = new Elemento[TOTAL];

    private CatalogoElementos() { }

    public static CatalogoElementos cargar(FileHandle archivo) {
        return desdeTexto(archivo.readString("UTF-8"));
    }

    /** Parseo independiente de LibGDX (útil para pruebas). */
    public static CatalogoElementos desdeTexto(String texto) {
        CatalogoElementos catalogo = new CatalogoElementos();
        int cargados = 0;
        for (String linea : texto.split("\\r?\\n")) {
            if (linea.isEmpty() || linea.charAt(0) == '#') continue;
            String[] c = linea.split("\\|", -1);
            if (c.length != 11) throw new IllegalStateException("Línea inválida en el catálogo: " + linea);
            int z = Integer.parseInt(c[0]);
            catalogo.elementos[z - 1] = new Elemento(z, c[1], c[2], Double.parseDouble(c[3]), "1".equals(c[4]),
                    Integer.parseInt(c[5]), Integer.parseInt(c[6]), CategoriaElemento.deTexto(c[7]), c[8], c[9], c[10]);
            cargados++;
        }
        if (cargados != TOTAL) throw new IllegalStateException("El catálogo debe tener 118 elementos y tiene " + cargados);
        return catalogo;
    }

    public Elemento porZ(int z) {
        if (z < 1 || z > TOTAL) throw new IllegalArgumentException("Número atómico fuera de rango: " + z);
        return elementos[z - 1];
    }

    /** Devuelve el elemento con ese símbolo (sin distinguir mayúsculas) o null. */
    public Elemento porSimbolo(String simbolo) {
        for (Elemento e : elementos) {
            if (e.simbolo.equalsIgnoreCase(simbolo)) return e;
        }
        return null;
    }

    public int total() { return TOTAL; }
}

package io.univalle.guardianes_demo.chemistry;

/** Familias/clasificaciones visibles en la tabla periódica. Java puro (sin dependencias de LibGDX). */
public enum CategoriaElemento {
    ALCALINO("Metales alcalinos", 0xE8603Cff),
    ALCALINOTERREO("Alcalinotérreos", 0xF0A030ff),
    TRANSICION("Metales de transición", 0x4C8DD9ff),
    OTRO_METAL("Otros metales", 0x6FB3A8ff),
    METALOIDE("Metaloides", 0x9AAE3Cff),
    NO_METAL("No metales", 0x4FC06Aff),
    HALOGENO("Halógenos", 0xC060C8ff),
    GAS_NOBLE("Gases nobles", 0x8E6FE0ff),
    LANTANIDO("Lantánidos", 0xE0709Cff),
    ACTINIDO("Actínidos", 0xC8506Cff);

    private final String etiqueta;
    private final int rgba;

    CategoriaElemento(String etiqueta, int rgba) {
        this.etiqueta = etiqueta;
        this.rgba = rgba;
    }

    public String etiqueta() { return etiqueta; }

    /** Color en formato RGBA8888 (0xRRGGBBAA). */
    public int rgba() { return rgba; }

    public static CategoriaElemento deTexto(String texto) {
        return CategoriaElemento.valueOf(texto.trim());
    }
}

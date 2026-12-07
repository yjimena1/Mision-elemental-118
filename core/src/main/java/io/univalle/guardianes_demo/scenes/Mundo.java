package io.univalle.guardianes_demo.scenes;

import com.badlogic.gdx.graphics.Color;
import io.univalle.guardianes_demo.ui.Estilo;

/** Los cuatro mundos del juego. */
public enum Mundo {
    LABORATORIO(1, "EL LABORATORIO HA PERDIDO SUS ELEMENTOS",
            "Explora el laboratorio, recupera cinco elementos y aprende sus símbolos y números atómicos.", true, Estilo.AZUL),
    ATOMICO(2, "CONSTRUCCIÓN ATÓMICA",
            "Arma un átomo de hierro-56 con protones, neutrones y electrones.", true, Estilo.MORADO),
    PERIODICO(3, "EXPLORACIÓN PERIÓDICA",
            "Clasifica elementos por familia y aprende qué son los grupos y los períodos.", true, Estilo.VERDE),
    FABRICA(4, "FÁBRICA DE ELEMENTOS",
            "Fabrica objetos eligiendo el elemento cuyas propiedades encajan con cada uso.", true, Estilo.NARANJA);

    public final int numero;
    public final String titulo;
    public final String descripcion;
    public final boolean disponible;
    public final Color color;

    Mundo(int numero, String titulo, String descripcion, boolean disponible, Color color) {
        this.numero = numero;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.disponible = disponible;
        this.color = color;
    }
}

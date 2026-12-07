package io.univalle.guardianes_demo.input;

/** Lectura de la posición de las manos del estudiante, ya convertida a alturas y direcciones. Inmutable. */
public final class ControlManos {
    public enum ZonaAltura { ARRIBA, PECHO, ABAJO }

    public enum ZonaLateral { IZQUIERDA, CENTRO, DERECHA }

    public static final ControlManos AUSENTE =
            new ControlManos(false, false, ZonaAltura.PECHO, ZonaLateral.CENTRO, 0f, 0f);

    public final boolean personaDetectada;
    public final boolean manosDetectadas;
    public final ZonaAltura altura;
    public final ZonaLateral lateral;
    /** −1 (manos abajo) … +1 (manos arriba); 0 a la altura del pecho. */
    public final float alturaNormalizada;
    /** −1 (izquierda) … +1 (derecha) según la imagen espejo que ve el estudiante. */
    public final float lateralNormalizado;

    public ControlManos(boolean personaDetectada, boolean manosDetectadas, ZonaAltura altura, ZonaLateral lateral,
                        float alturaNormalizada, float lateralNormalizado) {
        this.personaDetectada = personaDetectada;
        this.manosDetectadas = manosDetectadas;
        this.altura = altura;
        this.lateral = lateral;
        this.alturaNormalizada = alturaNormalizada;
        this.lateralNormalizado = lateralNormalizado;
    }

    /** true si hay una persona con manos visibles y la lectura puede usarse para mover mecanismos. */
    public boolean utilizable() { return personaDetectada && manosDetectadas; }
}

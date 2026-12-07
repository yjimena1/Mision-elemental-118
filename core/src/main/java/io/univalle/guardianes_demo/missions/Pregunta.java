package io.univalle.guardianes_demo.missions;

import java.util.HashMap;
import java.util.Map;

/** Pregunta numérica (teclado propio del juego) o de opciones, con retroalimentación sobre cada error posible. */
public final class Pregunta {
    public final String enunciado;
    public final boolean numerica;
    public final int respuesta;
    public final String[] opciones;
    public final int correcta;
    public final String explicacion;
    private final String[] confusiones;
    private final Map<Integer, String> confusionesNumericas = new HashMap<>();
    private final String pistaGeneral;

    private Pregunta(String enunciado, boolean numerica, int respuesta, String[] opciones, int correcta,
                     String explicacion, String[] confusiones, String pistaGeneral) {
        this.enunciado = enunciado;
        this.numerica = numerica;
        this.respuesta = respuesta;
        this.opciones = opciones;
        this.correcta = correcta;
        this.explicacion = explicacion;
        this.confusiones = confusiones;
        this.pistaGeneral = pistaGeneral;
    }

    /** @param pista mensaje cuando el valor no coincide con ninguna confusión conocida. */
    public static Pregunta numerica(String enunciado, int respuesta, String pista, String explicacion) {
        return new Pregunta(enunciado, true, respuesta, null, -1, explicacion, null, pista);
    }

    /** @param confusiones texto para cada opción incorrecta (en la posición de la correcta puede ir null). */
    public static Pregunta opciones(String enunciado, String[] opciones, int correcta, String[] confusiones, String explicacion) {
        return new Pregunta(enunciado, false, -1, opciones, correcta, explicacion, confusiones, null);
    }

    /** Registra qué confundió el estudiante cuando da este valor incorrecto. */
    public Pregunta conConfusion(int valorIncorrecto, String mensaje) {
        confusionesNumericas.put(valorIncorrecto, mensaje);
        return this;
    }

    /** Para numéricas se pasa el valor escrito; para opciones, el índice elegido. */
    public boolean esCorrecta(int valor) {
        return numerica ? valor == respuesta : valor == correcta;
    }

    public String retroalimentacionError(int valor) {
        if (numerica) {
            String m = confusionesNumericas.get(valor);
            return m != null ? m : pistaGeneral;
        }
        if (valor >= 0 && valor < confusiones.length && confusiones[valor] != null) return confusiones[valor];
        return "Revisa de nuevo el enunciado e inténtalo otra vez.";
    }

    public String textoRespuestaCorrecta() {
        return numerica ? Integer.toString(respuesta) : opciones[correcta];
    }
}

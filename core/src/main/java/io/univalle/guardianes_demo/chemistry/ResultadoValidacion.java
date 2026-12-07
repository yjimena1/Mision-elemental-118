package io.univalle.guardianes_demo.chemistry;

/** Resultado de comparar un átomo construido con el átomo objetivo. */
public final class ResultadoValidacion {
    public final boolean protonesCorrectos;
    public final boolean neutronesCorrectos;
    public final boolean electronesCorrectos;
    public final String mensaje;

    public ResultadoValidacion(boolean protonesCorrectos, boolean neutronesCorrectos, boolean electronesCorrectos, String mensaje) {
        this.protonesCorrectos = protonesCorrectos;
        this.neutronesCorrectos = neutronesCorrectos;
        this.electronesCorrectos = electronesCorrectos;
        this.mensaje = mensaje;
    }

    public boolean correcto() {
        return protonesCorrectos && neutronesCorrectos && electronesCorrectos;
    }
}

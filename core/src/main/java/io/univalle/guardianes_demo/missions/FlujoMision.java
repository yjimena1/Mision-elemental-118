package io.univalle.guardianes_demo.missions;

/**
 * Máquina de estados de una misión: introducción → experimentación → resolución → explicación → evaluación.
 * No depende de LibGDX; las pantallas solo dibujan y le comunican los toques.
 */
public final class FlujoMision {
    private final ContenidoMision contenido;
    private EtapaMision etapa = EtapaMision.INTRODUCCION;
    private int dialogo;
    private int pagina;
    private int preguntaResolucion;
    private int preguntaEvaluacion;
    private int errores;
    private int aciertos;
    private boolean respondida;

    public FlujoMision(ContenidoMision contenido) { this.contenido = contenido; }

    public ContenidoMision contenido() { return contenido; }

    public EtapaMision etapa() { return etapa; }

    public int errores() { return errores; }

    public int aciertos() { return aciertos; }

    public int estrellas() { return SistemaEstrellas.calcular(errores); }

    // ----- Introducción -----
    public Dialogo dialogoActual() { return contenido.introduccion().get(dialogo); }

    public int indiceDialogo() { return dialogo; }

    public int totalDialogos() { return contenido.introduccion().size(); }

    /** Avanza el diálogo; al terminar pasa a la experimentación. */
    public void avanzarDialogo() {
        if (etapa != EtapaMision.INTRODUCCION) return;
        dialogo++;
        if (dialogo >= contenido.introduccion().size()) etapa = EtapaMision.EXPERIMENTACION;
    }

    // ----- Experimentación -----
    public void completarExperimentacion() {
        if (etapa == EtapaMision.EXPERIMENTACION) etapa = EtapaMision.RESOLUCION;
    }

    // ----- Preguntas (resolución y evaluación) -----
    public boolean enPreguntas() { return etapa == EtapaMision.RESOLUCION || etapa == EtapaMision.EVALUACION; }

    public Pregunta preguntaActual() {
        return etapa == EtapaMision.RESOLUCION ? contenido.resolucion().get(preguntaResolucion)
                : contenido.evaluacion().get(preguntaEvaluacion);
    }

    public int indicePregunta() { return etapa == EtapaMision.RESOLUCION ? preguntaResolucion : preguntaEvaluacion; }

    public int totalPreguntas() {
        return etapa == EtapaMision.RESOLUCION ? contenido.resolucion().size() : contenido.evaluacion().size();
    }

    public boolean preguntaRespondida() { return respondida; }

    /** @return true si la respuesta es correcta. Si es incorrecta cuenta un error y la pregunta sigue abierta. */
    public boolean responder(int valor) {
        if (!enPreguntas() || respondida) return false;
        boolean ok = preguntaActual().esCorrecta(valor);
        if (ok) {
            aciertos++;
            respondida = true;
        } else {
            errores++;
        }
        return ok;
    }

    /** Pasa a la siguiente pregunta o a la siguiente etapa cuando la pregunta actual ya se respondió bien. */
    public void continuarDespuesDeAcertar() {
        if (!enPreguntas() || !respondida) return;
        respondida = false;
        if (etapa == EtapaMision.RESOLUCION) {
            preguntaResolucion++;
            if (preguntaResolucion >= contenido.resolucion().size()) etapa = EtapaMision.EXPLICACION;
        } else {
            preguntaEvaluacion++;
            if (preguntaEvaluacion >= contenido.evaluacion().size()) etapa = EtapaMision.COMPLETADA;
        }
    }

    // ----- Explicación -----
    public PaginaEducativa paginaActual() { return contenido.explicacion().get(pagina); }

    public int indicePagina() { return pagina; }

    public int totalPaginas() { return contenido.explicacion().size(); }

    public void paginaAnterior() {
        if (etapa == EtapaMision.EXPLICACION && pagina > 0) pagina--;
    }

    /** Avanza la página; tras la última, pasa a la evaluación. */
    public void paginaSiguiente() {
        if (etapa != EtapaMision.EXPLICACION) return;
        pagina++;
        if (pagina >= contenido.explicacion().size()) {
            pagina = contenido.explicacion().size() - 1;
            etapa = EtapaMision.EVALUACION;
        }
    }

    public boolean completada() { return etapa == EtapaMision.COMPLETADA; }
}

package io.univalle.guardianes_demo.chemistry;

/** Datos inmutables de un elemento químico (cargados desde assets/data/elementos.csv). */
public final class Elemento {
    public final int numeroAtomico;
    public final String simbolo;
    public final String nombre;
    public final double masaAtomica;
    /** true si la masa mostrada es el número másico del isótopo más estable (elementos sin isótopos estables). */
    public final boolean masaEsNumeroMasico;
    /** Grupo 1–18; 0 para los elementos del bloque f (lantánidos y actínidos). */
    public final int grupo;
    public final int periodo;
    public final CategoriaElemento categoria;
    public final String estadoNormal;
    public final String propiedades;
    public final String aplicaciones;
    public final String configuracionCompleta;
    public final String configuracionAbreviada;

    public Elemento(int numeroAtomico, String simbolo, String nombre, double masaAtomica, boolean masaEsNumeroMasico,
                    int grupo, int periodo, CategoriaElemento categoria, String estadoNormal,
                    String propiedades, String aplicaciones) {
        this.numeroAtomico = numeroAtomico;
        this.simbolo = simbolo;
        this.nombre = nombre;
        this.masaAtomica = masaAtomica;
        this.masaEsNumeroMasico = masaEsNumeroMasico;
        this.grupo = grupo;
        this.periodo = periodo;
        this.categoria = categoria;
        this.estadoNormal = estadoNormal;
        this.propiedades = propiedades;
        this.aplicaciones = aplicaciones;
        this.configuracionCompleta = ConfiguracionElectronica.completa(numeroAtomico);
        this.configuracionAbreviada = ConfiguracionElectronica.abreviada(numeroAtomico);
    }

    /** Masa atómica relativa redondeada al entero más cercano (para el isótopo habitual). */
    public int masaRedondeada() {
        return (int) Math.round(masaAtomica);
    }

    /** Texto de masa con coma decimal; entre paréntesis si es un número másico. */
    public String masaTexto() {
        if (masaEsNumeroMasico) return "(" + (int) masaAtomica + ")";
        String s = Double.toString(masaAtomica).replace('.', ',');
        return s.endsWith(",0") ? s.substring(0, s.length() - 2) : s;
    }

    public String grupoTexto() {
        return grupo == 0 ? "Bloque f" : Integer.toString(grupo);
    }

    /** Los elementos con Z ≥ 104 tienen pocos átomos producidos: su clasificación y configuración son predicciones. */
    public boolean datosPredichos() {
        return numeroAtomico >= 104;
    }
}

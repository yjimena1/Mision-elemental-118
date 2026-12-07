package io.univalle.guardianes_demo.chemistry;

/** Átomo o ion descrito por sus partículas. Inmutable. */
public final class Atomo {
    public final int protones;
    public final int neutrones;
    public final int electrones;

    public Atomo(int protones, int neutrones, int electrones) {
        if (protones < 0 || neutrones < 0 || electrones < 0) throw new IllegalArgumentException("Cantidad negativa de partículas");
        this.protones = protones;
        this.neutrones = neutrones;
        this.electrones = electrones;
    }

    /** Átomo neutro de un isótopo: Z protones, A−Z neutrones y Z electrones. */
    public static Atomo neutroDeIsotopo(int numeroAtomico, int numeroMasico) {
        return new Atomo(numeroAtomico, CalculadoraAtomica.neutrones(numeroMasico, numeroAtomico), numeroAtomico);
    }

    public int numeroAtomico() { return protones; }
    public int numeroMasico() { return protones + neutrones; }
    public int carga() { return protones - electrones; }
    public boolean esNeutro() { return carga() == 0; }
}

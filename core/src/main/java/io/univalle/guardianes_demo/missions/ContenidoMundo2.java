package io.univalle.guardianes_demo.missions;

import io.univalle.guardianes_demo.chemistry.Atomo;
import io.univalle.guardianes_demo.chemistry.CalculadoraAtomica;
import io.univalle.guardianes_demo.chemistry.CatalogoElementos;
import io.univalle.guardianes_demo.chemistry.ConfiguracionElectronica;
import io.univalle.guardianes_demo.chemistry.Elemento;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Mundo 2: CONSTRUCCIÓN ATÓMICA. Desafío principal: hierro-56. */
public final class ContenidoMundo2 implements ContenidoMision {
    public static final int NUMERO_ATOMICO = 26;
    public static final int NUMERO_MASICO = 56;
    private static final String ROBI = "Robi-118";

    private final CatalogoElementos catalogo;

    public ContenidoMundo2(CatalogoElementos catalogo) { this.catalogo = catalogo; }

    /** Átomo objetivo que el estudiante debe construir (calculado, no escrito a mano). */
    public Atomo atomoObjetivo() { return Atomo.neutroDeIsotopo(NUMERO_ATOMICO, NUMERO_MASICO); }

    public Elemento elemento() { return catalogo.porZ(NUMERO_ATOMICO); }

    @Override public String id() { return "mundo2"; }

    @Override public String titulo() { return "MUNDO 2: CONSTRUCCIÓN ATÓMICA"; }

    @Override
    public List<Dialogo> introduccion() {
        Elemento fe = elemento();
        return Arrays.asList(
                new Dialogo(ROBI, "El reactor cuántico necesita un átomo de " + CalculadoraAtomica.notacionIsotopo(fe, NUMERO_MASICO) + " para encenderse."),
                new Dialogo(ROBI, "Un átomo se arma con protones y neutrones en el núcleo, y con electrones que giran en capas."),
                new Dialogo(ROBI, "Arrastra cada partícula a su lugar: protones y neutrones al núcleo, electrones a las órbitas."),
                new Dialogo(ROBI, "Yo comprobaré tus números. Cuando creas que está listo, pulsa VERIFICAR."));
    }

    @Override
    public List<Pregunta> resolucion() {
        Atomo atomo = atomoObjetivo();
        int[] capas = ConfiguracionElectronica.electronesPorCapa(NUMERO_ATOMICO);
        int ultima = capas[capas.length - 1];
        int ion = CalculadoraAtomica.carga(atomo.protones, atomo.electrones - 2);
        List<Pregunta> lista = new ArrayList<>();
        lista.add(Pregunta.numerica("Fe-56 tiene Z = " + atomo.protones + " y N = " + atomo.neutrones
                        + ". Calcula su número másico: A = Z + N.",
                CalculadoraAtomica.numeroMasico(atomo.protones, atomo.neutrones),
                "El número másico suma protones y neutrones: A = Z + N.",
                "A = " + atomo.protones + " + " + atomo.neutrones + " = " + atomo.numeroMasico() + ".")
                .conConfusion(atomo.neutrones - atomo.protones, "Restaste. El número másico se obtiene sumando protones y neutrones.")
                .conConfusion(atomo.protones, "26 es solo la cantidad de protones; falta sumar los neutrones."));
        lista.add(Pregunta.numerica("Si el átomo neutro de hierro pierde 2 electrones, ¿cuántos electrones le quedan?",
                atomo.electrones - 2,
                "Parte de los " + atomo.electrones + " electrones del átomo neutro y réstale los que pierde.",
                "Electrones restantes = " + atomo.electrones + " − 2 = " + (atomo.electrones - 2) + ".")
                .conConfusion(atomo.electrones + 2, "Sumaste: perder electrones significa que hay menos, no más.")
                .conConfusion(2, "2 son los electrones que se pierden, no los que quedan."));
        lista.add(Pregunta.numerica("El ion Fe²⁺ tiene " + atomo.protones + " protones y " + (atomo.electrones - 2)
                        + " electrones. ¿Cuál es su carga neta? (escribe solo el número)",
                ion,
                "Carga neta = protones − electrones.",
                "Carga = " + atomo.protones + " − " + (atomo.electrones - 2) + " = +" + ion + ".")
                .conConfusion(atomo.protones, "26 es la cantidad de protones. La carga es la diferencia entre protones y electrones."));
        lista.add(Pregunta.numerica("Según la distribución por capas del hierro (" + capasTexto(capas) + "), ¿cuántos electrones tiene su última capa?",
                ultima,
                "Mira el último número de la distribución por capas.",
                "La última capa (n = " + capas.length + ") tiene " + ultima + " electrones.")
                .conConfusion(capas[capas.length - 2], "14 pertenece a la capa anterior (n = " + (capas.length - 1) + "). Busca la última."));
        return lista;
    }

    private static String capasTexto(int[] capas) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < capas.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(capas[i]);
        }
        return sb.toString();
    }

    @Override
    public List<PaginaEducativa> explicacion() {
        Elemento fe = elemento();
        Atomo atomo = atomoObjetivo();
        int[] capas = ConfiguracionElectronica.electronesPorCapa(NUMERO_ATOMICO);
        return Arrays.asList(
                new PaginaEducativa("CONCEPTO", "Las tres partículas del átomo",
                        "Protón: carga positiva (+), está en el núcleo.",
                        "Neutrón: sin carga, también está en el núcleo.",
                        "Electrón: carga negativa (−), gira alrededor del núcleo en capas."),
                new PaginaEducativa("DEFINICIÓN", "Números que describen el átomo",
                        "Número atómico (Z): cantidad de protones.",
                        "Número másico (A): suma de protones y neutrones.",
                        "Carga neta: protones − electrones. Si es 0, el átomo es neutro."),
                new PaginaEducativa("FÓRMULA, VARIABLES Y UNIDADES", "Fórmulas que usaremos",
                        "A = Z + N        N = A − Z        Carga = p − e",
                        "Variables: Z (protones), N (neutrones), A (número másico), p (protones), e (electrones).",
                        "Unidades: cantidades enteras de partículas. La carga se mide en unidades de carga elemental (+1, −1…)."),
                new PaginaEducativa("DATOS Y DESARROLLO PASO A PASO", CalculadoraAtomica.notacionIsotopo(fe, NUMERO_MASICO) + " paso a paso",
                        "Datos: " + fe.nombre + " tiene Z = " + atomo.protones + " y A = " + NUMERO_MASICO + ".",
                        "Neutrones: N = " + NUMERO_MASICO + " − " + atomo.protones + " = " + atomo.neutrones + ".",
                        "Electrones (átomo neutro) = protones = " + atomo.electrones + ".",
                        "Configuración electrónica: " + fe.configuracionAbreviada + "  →  capas: " + capasTexto(capas) + "."),
                new PaginaEducativa("RESULTADO", "El átomo terminado",
                        "Protones: " + atomo.protones + "   Neutrones: " + atomo.neutrones + "   Electrones: " + atomo.electrones,
                        "Carga neta: " + atomo.carga() + "  (" + CalculadoraAtomica.describirCarga(atomo.carga()) + ").",
                        "Masa aproximada: " + CalculadoraAtomica.masaAproximada(atomo.protones, atomo.neutrones) + " u."),
                new PaginaEducativa("APLICACIÓN EN LA VIDA REAL", "Átomos que usamos todos los días",
                        fe.nombre + ": " + fe.aplicaciones,
                        "Entender cómo se forma un átomo ayuda a explicar la electricidad, los imanes y los iones que tu cuerpo necesita."));
    }

    @Override
    public List<Pregunta> evaluacion() {
        Atomo fe = atomoObjetivo();
        int protonesCl = 17;
        int electronesCl = protonesCl + 1;
        List<Pregunta> lista = new ArrayList<>();
        lista.add(Pregunta.opciones("¿Dónde se encuentran los protones y los neutrones?",
                new String[]{"En las capas", "En el núcleo", "Fuera del átomo", "Dentro de los electrones"}, 1,
                new String[]{"En las capas giran los electrones, no los protones ni los neutrones.",
                        null,
                        "Todas las partículas forman parte del átomo.",
                        "Los electrones son partículas independientes; no contienen protones."},
                "Los protones y los neutrones forman el núcleo."));
        lista.add(Pregunta.opciones("¿Qué partícula tiene carga negativa?",
                new String[]{"El protón", "El neutrón", "El electrón", "El núcleo"}, 2,
                new String[]{"El protón tiene carga positiva.",
                        "El neutrón no tiene carga.",
                        null,
                        "El núcleo tiene carga positiva porque contiene protones."},
                "El electrón es la partícula con carga negativa."));
        lista.add(Pregunta.opciones("¿Cuántos neutrones tiene el hierro-56?",
                new String[]{Integer.toString(fe.protones), Integer.toString(fe.neutrones),
                        Integer.toString(NUMERO_MASICO), Integer.toString(fe.protones + NUMERO_MASICO)}, 1,
                new String[]{"26 es el número de protones.",
                        null,
                        "56 es el número másico; debes restar Z.",
                        "Sumaste en vez de restar."},
                "N = " + NUMERO_MASICO + " − " + fe.protones + " = " + fe.neutrones + "."));
        lista.add(Pregunta.opciones("Un átomo neutro de sodio tiene 11 protones. ¿Cuántos electrones tiene?",
                new String[]{"10", "12", "22", Integer.toString(CalculadoraAtomica.electronesNeutro(11))}, 3,
                new String[]{"Con 10 electrones el átomo tendría carga +1.",
                        "Con 12 electrones el átomo tendría carga −1.",
                        "Duplicaste los protones; en un átomo neutro se igualan.",
                        null},
                "En un átomo neutro, electrones = protones."));
        lista.add(Pregunta.opciones("El ion cloruro Cl⁻ tiene 17 protones. ¿Cuántos electrones tiene?",
                new String[]{"16", "17", Integer.toString(electronesCl), "35"}, 2,
                new String[]{"Con 16 electrones el ion sería Cl⁺.",
                        "Con 17 electrones el átomo sería neutro, no Cl⁻.",
                        null,
                        "35 es aproximadamente el número másico del cloro, no la cantidad de electrones."},
                "Cl⁻ ganó 1 electrón: " + protonesCl + " + 1 = " + electronesCl + "."));
        return lista;
    }
}

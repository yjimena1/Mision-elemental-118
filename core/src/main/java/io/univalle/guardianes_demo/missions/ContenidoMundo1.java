package io.univalle.guardianes_demo.missions;

import io.univalle.guardianes_demo.chemistry.Atomo;
import io.univalle.guardianes_demo.chemistry.CalculadoraAtomica;
import io.univalle.guardianes_demo.chemistry.CatalogoElementos;
import io.univalle.guardianes_demo.chemistry.Elemento;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Mundo 1: EL LABORATORIO HA PERDIDO SUS ELEMENTOS. Todos los valores salen de CalculadoraAtomica y del catálogo. */
public final class ContenidoMundo1 implements ContenidoMision {
    /** Elementos que hay que recuperar y su isótopo habitual (número másico). */
    public static final int[] Z_ELEMENTOS = {1, 8, 6, 26, 79};
    public static final int[] A_ISOTOPOS = {1, 16, 12, 56, 197};

    private static final String ROBI = "Robi-118";

    private final CatalogoElementos catalogo;

    public ContenidoMundo1(CatalogoElementos catalogo) { this.catalogo = catalogo; }

    @Override public String id() { return "mundo1"; }

    @Override public String titulo() { return "MUNDO 1: EL LABORATORIO HA PERDIDO SUS ELEMENTOS"; }

    @Override
    public List<Dialogo> introduccion() {
        return Arrays.asList(
                new Dialogo(ROBI, "¡Alerta! Una explosión de energía dispersó cinco elementos químicos por el laboratorio."),
                new Dialogo(ROBI, "Eres el Zorro Científico. Solo tú puedes recuperar Hidrógeno, Oxígeno, Carbono, Hierro y Oro."),
                new Dialogo(ROBI, "Cada elemento brilla como un cristal. Recógelo, descubre su símbolo y supera su desafío."),
                new Dialogo(ROBI, "El Oro está dentro de una vitrina alta. Usa el brazo mecánico con los botones o moviendo tus manos frente a la cámara."));
    }

    @Override
    public List<Pregunta> resolucion() {
        Elemento h = catalogo.porZ(1), o = catalogo.porZ(8), c = catalogo.porZ(6), fe = catalogo.porZ(26), au = catalogo.porZ(79);
        List<Pregunta> lista = new ArrayList<>();
        lista.add(Pregunta.numerica("El " + h.nombre + " tiene número atómico " + h.numeroAtomico
                        + ". ¿Cuántos electrones tiene un átomo neutro de hidrógeno?",
                CalculadoraAtomica.electronesNeutro(h.numeroAtomico),
                "En un átomo neutro, los electrones son iguales a los protones, y los protones son el número atómico.",
                "Electrones = protones = Z = " + h.numeroAtomico + "."));
        lista.add(Pregunta.numerica("El " + o.nombre + " tiene número atómico " + o.numeroAtomico
                        + ". ¿Cuántos protones tiene su átomo?",
                CalculadoraAtomica.protones(o.numeroAtomico),
                "El número atómico (Z) es justamente la cantidad de protones del núcleo.",
                "Protones = Z = " + o.numeroAtomico + "."));
        int nC = CalculadoraAtomica.neutrones(A_ISOTOPOS[2], c.numeroAtomico);
        lista.add(Pregunta.numerica("El carbono-12 tiene Z = " + c.numeroAtomico + " y A = " + A_ISOTOPOS[2]
                        + ". ¿Cuántos neutrones tiene?", nC,
                "Usa N = A − Z: resta el número atómico al número másico.",
                "N = " + A_ISOTOPOS[2] + " − " + c.numeroAtomico + " = " + nC + ".")
                .conConfusion(A_ISOTOPOS[2], "12 es el número másico: incluye protones y neutrones. Debes restar los protones.")
                .conConfusion(c.numeroAtomico, "6 es el número atómico; los neutrones se calculan con N = A − Z."));
        int nFe = CalculadoraAtomica.neutrones(A_ISOTOPOS[3], fe.numeroAtomico);
        lista.add(Pregunta.numerica("El hierro-56 tiene Z = " + fe.numeroAtomico + " y A = " + A_ISOTOPOS[3]
                        + ". ¿Cuántos neutrones tiene?", nFe,
                "Usa N = A − Z: resta el número atómico al número másico.",
                "N = " + A_ISOTOPOS[3] + " − " + fe.numeroAtomico + " = " + nFe + ".")
                .conConfusion(A_ISOTOPOS[3], "56 es el número másico (protones + neutrones). Resta los 26 protones.")
                .conConfusion(fe.numeroAtomico, "26 es la cantidad de protones, no de neutrones.")
                .conConfusion(A_ISOTOPOS[3] + fe.numeroAtomico, "Sumaste en vez de restar. Para los neutrones: N = A − Z."));
        lista.add(Pregunta.numerica("El " + au.nombre + " tiene número atómico " + au.numeroAtomico
                        + ". ¿Cuántos electrones tiene un átomo neutro de oro?",
                CalculadoraAtomica.electronesNeutro(au.numeroAtomico),
                "Un átomo neutro tiene tantos electrones como protones.",
                "Electrones = protones = Z = " + au.numeroAtomico + "."));
        return lista;
    }

    @Override
    public List<PaginaEducativa> explicacion() {
        Elemento fe = catalogo.porZ(26);
        int a = A_ISOTOPOS[3];
        List<String> desarrollo = CalculadoraAtomica.pasosNeutrones(fe, a);
        Atomo atomo = Atomo.neutroDeIsotopo(fe.numeroAtomico, a);
        return Arrays.asList(
                new PaginaEducativa("CONCEPTO Y DEFINICIÓN", "¿Qué identifica a un elemento?",
                        "Todo elemento químico se reconoce por su número atómico (Z).",
                        "Definición: el número atómico es la cantidad de protones que hay en el núcleo.",
                        "Si un átomo es neutro, tiene tantos electrones como protones."),
                new PaginaEducativa("FÓRMULA, VARIABLES Y UNIDADES", "Calcular neutrones",
                        "Fórmula: N = A − Z",
                        "Variables: Z = número atómico (protones), A = número másico (protones + neutrones), N = neutrones.",
                        "Unidades: son cantidades de partículas, es decir, números enteros. La masa del átomo se expresa en u (unidades de masa atómica)."),
                new PaginaEducativa("DATOS Y DESARROLLO PASO A PASO", "Ejemplo: hierro-56",
                        desarrollo.get(0), desarrollo.get(1), desarrollo.get(2)),
                new PaginaEducativa("RESULTADO", "Así es un átomo neutro de " + CalculadoraAtomica.notacionIsotopo(fe, a),
                        desarrollo.get(3),
                        "Protones: " + atomo.protones + "   Neutrones: " + atomo.neutrones + "   Electrones: " + atomo.electrones,
                        "Carga total: " + atomo.carga() + " (" + CalculadoraAtomica.describirCarga(atomo.carga()) + ")."),
                new PaginaEducativa("APLICACIÓN EN LA VIDA REAL", "El hierro en tu vida",
                        "Fe es el símbolo del hierro: " + fe.aplicaciones,
                        "Conocer protones y neutrones permite a científicos y médicos identificar isótopos y estudiar materiales."));
    }

    @Override
    public List<Pregunta> evaluacion() {
        Elemento au = catalogo.porSimbolo("Au"), ag = catalogo.porSimbolo("Ag"), fe = catalogo.porZ(26), c = catalogo.porZ(6), o = catalogo.porZ(8);
        int nFe = CalculadoraAtomica.neutrones(A_ISOTOPOS[3], fe.numeroAtomico);
        List<Pregunta> lista = new ArrayList<>();
        lista.add(Pregunta.opciones("¿Qué número identifica a cada elemento químico?",
                new String[]{"El número másico (A)", "El número atómico (Z)", "La cantidad de neutrones", "La cantidad de electrones"}, 1,
                new String[]{"Confundiste A con Z: el número másico suma protones y neutrones y cambia entre isótopos del mismo elemento.",
                        null,
                        "Los neutrones pueden variar sin que el elemento cambie (isótopos).",
                        "Los electrones cambian cuando el átomo forma iones; el elemento sigue siendo el mismo."},
                "El número atómico (Z) es único para cada elemento."));
        lista.add(Pregunta.opciones("¿Cuál es el símbolo químico del " + au.nombre + "?",
                new String[]{ag.simbolo, "Or", au.simbolo, "Go"}, 2,
                new String[]{ag.simbolo + " es el símbolo de la " + ag.nombre + ", no del oro.",
                        "\"Or\" no es un símbolo de elemento. El oro viene del latín aurum.",
                        null,
                        "\"Go\" no es un símbolo de elemento. El oro viene del latín aurum."},
                "El símbolo del oro es Au, del latín aurum."));
        lista.add(Pregunta.opciones("En un átomo neutro, ¿qué partículas son iguales en número?",
                new String[]{"Protones y neutrones", "Neutrones y electrones", "Protones y electrones", "Solo los electrones"}, 2,
                new String[]{"Los neutrones pueden ser más, menos o igual que los protones; no es una regla.",
                        "Los neutrones no están ligados al número de electrones.",
                        null,
                        "Un átomo neutro necesita las mismas cargas positivas (protones) que negativas (electrones)."},
                "Protones y electrones se igualan para que la carga total sea cero."));
        lista.add(Pregunta.opciones("¿Cuántos neutrones tiene el hierro-56 (Z = " + fe.numeroAtomico + ")?",
                new String[]{Integer.toString(fe.numeroAtomico), Integer.toString(A_ISOTOPOS[3]), Integer.toString(nFe),
                        Integer.toString(fe.numeroAtomico + A_ISOTOPOS[3])}, 2,
                new String[]{"26 es el número de protones, no de neutrones.",
                        "56 es el número másico; para los neutrones hay que restar Z.",
                        null,
                        "Sumaste Z y A. Los neutrones se obtienen con una resta: N = A − Z."},
                "N = " + A_ISOTOPOS[3] + " − " + fe.numeroAtomico + " = " + nFe + "."));
        lista.add(Pregunta.opciones("¿Cuántos electrones tiene un átomo neutro de " + c.nombre.toLowerCase() + "?",
                new String[]{"4", "12", Integer.toString(c.numeroAtomico), Integer.toString(o.numeroAtomico)}, 2,
                new String[]{"El carbono tiene 4 electrones en su última capa, pero en total tiene 6.",
                        "12 es el número másico del carbono-12, no la cantidad de electrones.",
                        null,
                        "8 es el número atómico del oxígeno, no del carbono."},
                "Electrones = Z = " + c.numeroAtomico + "."));
        return lista;
    }
}

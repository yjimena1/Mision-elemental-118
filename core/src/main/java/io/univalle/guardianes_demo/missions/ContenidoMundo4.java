package io.univalle.guardianes_demo.missions;

import io.univalle.guardianes_demo.chemistry.CalculadoraAtomica;
import io.univalle.guardianes_demo.chemistry.CatalogoElementos;
import io.univalle.guardianes_demo.chemistry.Elemento;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Mundo 4: FÁBRICA DE ELEMENTOS. El estudiante fabrica objetos eligiendo el elemento cuyas propiedades encajan con el uso.
 * La respuesta correcta de cada pedido se valida con el texto de aplicaciones del catálogo (no está escrita a mano).
 */
public final class ContenidoMundo4 implements ContenidoMision {

    /** Pedido de la fábrica. {@code clave} es una frase que debe aparecer en las aplicaciones del elemento correcto. */
    public static final class Pedido {
        public final String objeto;
        public final String necesidad;
        public final String clave;
        public final int zCorrecto;
        public final int[] zDistractores;

        Pedido(String objeto, String necesidad, String clave, int zCorrecto, int... zDistractores) {
            this.objeto = objeto;
            this.necesidad = necesidad;
            this.clave = clave;
            this.zCorrecto = zCorrecto;
            this.zDistractores = zDistractores;
        }
    }

    public static final Pedido[] PEDIDOS = {
            new Pedido("Cable eléctrico", "un metal que conduzca muy bien la electricidad", "cables eléctricos", 29, 16, 2, 10),
            new Pedido("Globo de fiesta", "un gas muy ligero que no reaccione", "globos", 2, 26, 29, 74),
            new Pedido("Foco incandescente", "un metal con un punto de fusión altísimo para el filamento", "filamentos", 74, 11, 20, 17),
            new Pedido("Chip de computadora", "un semiconductor", "chips", 14, 10, 12, 16),
            new Pedido("Viga de construcción", "un metal resistente y abundante", "construcción", 26, 2, 10, 3)};

    private static final String ROBI = "Robi-118";
    private final CatalogoElementos catalogo;

    public ContenidoMundo4(CatalogoElementos catalogo) { this.catalogo = catalogo; }

    /** Números atómicos de las cuatro opciones de un pedido; la correcta va en una posición distinta según el pedido. */
    public static int[] opcionesDe(int indicePedido) {
        Pedido p = PEDIDOS[indicePedido];
        int[] opciones = new int[4];
        int correcta = posicionCorrecta(indicePedido);
        int k = 0;
        for (int i = 0; i < 4; i++) opciones[i] = i == correcta ? p.zCorrecto : p.zDistractores[k++];
        return opciones;
    }

    public static int posicionCorrecta(int indicePedido) { return (indicePedido * 3 + 1) % 4; }

    @Override public String id() { return "mundo4"; }

    @Override public String titulo() { return "MUNDO 4: FÁBRICA DE ELEMENTOS"; }

    @Override
    public List<Dialogo> introduccion() {
        return Arrays.asList(
                new Dialogo(ROBI, "¡Bienvenido a la Fábrica de Elementos! Llegaron cinco pedidos urgentes."),
                new Dialogo(ROBI, "Cada objeto necesita un material con las propiedades adecuadas. Un elemento no sirve para todo."),
                new Dialogo(ROBI, "Lee el pedido, elige el elemento y mira cómo se fabrica."),
                new Dialogo(ROBI, "Si eliges mal, te diré para qué se usa realmente ese elemento."));
    }

    @Override
    public List<Pregunta> resolucion() {
        Elemento he = catalogo.porZ(2), w = catalogo.porZ(74), fe = catalogo.porZ(26), o = catalogo.porZ(8), h = catalogo.porZ(1);
        int nHe = CalculadoraAtomica.neutrones(4, he.numeroAtomico);
        int nW = CalculadoraAtomica.neutrones(184, w.numeroAtomico);
        int dosFe = CalculadoraAtomica.masaFormula(new int[]{56}, new int[]{2});
        int o2 = CalculadoraAtomica.masaFormula(new int[]{16}, new int[]{2});
        int agua = CalculadoraAtomica.masaFormula(new int[]{1, 16}, new int[]{2, 1});
        List<Pregunta> lista = new ArrayList<>();
        lista.add(Pregunta.numerica("El globo se llena con helio-4 (Z = " + he.numeroAtomico + "). ¿Cuántos neutrones tiene cada átomo?", nHe,
                "Usa N = A − Z.", "N = 4 − " + he.numeroAtomico + " = " + nHe + ".")
                .conConfusion(4, "4 es el número másico. Resta los protones: N = A − Z."));
        lista.add(Pregunta.numerica("El filamento del foco es de wolframio-184 (Z = " + w.numeroAtomico + "). ¿Cuántos neutrones tiene?", nW,
                "Usa N = A − Z.", "N = 184 − " + w.numeroAtomico + " = " + nW + ".")
                .conConfusion(184, "184 es el número másico. Resta el número atómico.")
                .conConfusion(w.numeroAtomico, "74 es la cantidad de protones, no de neutrones."));
        lista.add(Pregunta.numerica("Una pieza lleva 2 átomos de hierro-56. ¿Cuál es su masa aproximada en u? (suma de los números másicos)", dosFe,
                "Multiplica la cantidad de átomos por el número másico de cada uno.", "Masa = 2 × 56 = " + dosFe + " u.")
                .conConfusion(56, "56 u es la masa de un solo átomo. Son 2 átomos."));
        lista.add(Pregunta.numerica("La molécula de oxígeno es O₂ (2 átomos de oxígeno-16). ¿Cuál es su masa aproximada en u?", o2,
                "Cantidad de átomos × número másico.", "Masa de O₂ = 2 × 16 = " + o2 + " u.")
                .conConfusion(16, "16 u es la masa de un solo átomo de oxígeno."));
        lista.add(Pregunta.numerica("El agua es H₂O: 2 átomos de hidrógeno-1 y 1 de oxígeno-16. ¿Cuál es su masa aproximada en u?", agua,
                "Suma: 2 × 1 + 1 × 16.", "Masa de H₂O = 2 × 1 + 1 × 16 = " + agua + " u.")
                .conConfusion(17, "Sumaste un solo hidrógeno. Hay 2 átomos de hidrógeno.")
                .conConfusion(16, "Falta sumar los átomos de hidrógeno."));
        return lista;
    }

    @Override
    public List<PaginaEducativa> explicacion() {
        int agua = CalculadoraAtomica.masaFormula(new int[]{1, 16}, new int[]{2, 1});
        Elemento cu = catalogo.porZ(29), fe = catalogo.porZ(26);
        return Arrays.asList(
                new PaginaEducativa("CONCEPTO", "Propiedades y usos",
                        "Cada elemento tiene propiedades propias: si conduce la electricidad, su punto de fusión, su densidad, su reactividad.",
                        "Elegimos el material de un objeto según las propiedades que necesita."),
                new PaginaEducativa("DEFINICIÓN", "Masa de una fórmula",
                        "Una molécula es un grupo de átomos unidos. Su masa aproximada es la suma de las masas de sus átomos.",
                        "Se mide en u (unidades de masa atómica)."),
                new PaginaEducativa("FÓRMULA, VARIABLES Y UNIDADES", "Cómo se calcula",
                        "Masa = (cantidad de átomos × número másico) de cada elemento, sumados.",
                        "Variables: cantidad de átomos (subíndice de la fórmula) y número másico A de cada isótopo.",
                        "Unidades: u."),
                new PaginaEducativa("DATOS Y DESARROLLO PASO A PASO", "Ejemplo: agua, H₂O",
                        "Datos: 2 átomos de hidrógeno-1 y 1 átomo de oxígeno-16.",
                        "Desarrollo: 2 × 1 + 1 × 16",
                        "Suma: 2 + 16"),
                new PaginaEducativa("RESULTADO", "La masa del agua",
                        "La masa aproximada de H₂O es " + agua + " u.",
                        "Con el mismo método puedes calcular la masa de cualquier fórmula."),
                new PaginaEducativa("APLICACIÓN EN LA VIDA REAL", "De la propiedad al producto",
                        cu.nombre + ": " + cu.propiedades + " Se usa en: " + cu.aplicaciones,
                        fe.nombre + ": " + fe.aplicaciones));
    }

    @Override
    public List<Pregunta> evaluacion() {
        Elemento w = catalogo.porZ(74), hg = catalogo.porZ(80), na = catalogo.porZ(11), he = catalogo.porZ(2);
        int agua = CalculadoraAtomica.masaFormula(new int[]{1, 16}, new int[]{2, 1});
        List<Pregunta> lista = new ArrayList<>();
        lista.add(Pregunta.opciones("¿Qué propiedad hace al cobre ideal para los cables?",
                new String[]{"Es un gas muy ligero", "Es un excelente conductor eléctrico", "Tiene el punto de fusión más bajo", "Es radiactivo"}, 1,
                new String[]{"Un gas no sirve para fabricar cables.", null,
                        "El punto de fusión no es lo que importa en un cable.", "Un material radiactivo sería peligroso en un cable."},
                "El cobre conduce muy bien la electricidad."));
        lista.add(Pregunta.opciones("¿Por qué se usa helio en los globos?",
                new String[]{"Es muy denso", "Es un metal blando", "Es muy ligero y no reacciona", "Es radiactivo"}, 2,
                new String[]{"Un gas denso haría que el globo no flote.", "El helio no es un metal.", null, "El helio no es radiactivo."},
                he.nombre + ": " + he.propiedades));
        lista.add(Pregunta.opciones("¿Qué elemento se usa en el filamento de los focos por su altísimo punto de fusión?",
                new String[]{hg.nombre, na.nombre, he.nombre, w.nombre}, 3,
                new String[]{hg.nombre + ": " + hg.propiedades, na.nombre + ": " + na.propiedades, he.nombre + ": " + he.propiedades, null},
                w.nombre + ": " + w.propiedades));
        lista.add(Pregunta.opciones("El silicio es un semiconductor. ¿Dónde se usa?",
                new String[]{"En chips y paneles solares", "En globos", "En letreros de neón", "En termómetros antiguos"}, 0,
                new String[]{null, "Los globos usan helio, un gas ligero.", "Los letreros luminosos usan neón.", "Los termómetros antiguos usaban mercurio."},
                catalogo.porZ(14).aplicaciones));
        lista.add(Pregunta.opciones("¿Cuál es la masa aproximada de una molécula de agua (H₂O) en u?",
                new String[]{"17", Integer.toString(agua), "10", "34"}, 1,
                new String[]{"Sumaste un solo hidrógeno.", null, "Restaste en vez de sumar.", "Duplicaste la suma."},
                "2 × 1 + 1 × 16 = " + agua + " u."));
        return lista;
    }
}

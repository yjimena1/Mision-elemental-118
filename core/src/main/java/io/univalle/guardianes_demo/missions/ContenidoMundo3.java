package io.univalle.guardianes_demo.missions;

import io.univalle.guardianes_demo.chemistry.CalculadoraAtomica;
import io.univalle.guardianes_demo.chemistry.CatalogoElementos;
import io.univalle.guardianes_demo.chemistry.CategoriaElemento;
import io.univalle.guardianes_demo.chemistry.ConfiguracionElectronica;
import io.univalle.guardianes_demo.chemistry.Elemento;
import io.univalle.guardianes_demo.periodic.ClasificadorPeriodico;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Mundo 3: EXPLORACIÓN PERIÓDICA (grupos, períodos y familias). Los datos salen del catálogo y de ClasificadorPeriodico. */
public final class ContenidoMundo3 implements ContenidoMision {
    /** Elementos que el estudiante debe clasificar (uno por familia, mezclados). */
    public static final int[] Z_TARJETAS = {17, 20, 8, 26, 10, 11, 14, 13};
    /** Familias de destino, en el orden en que aparecen en pantalla. */
    public static final CategoriaElemento[] FAMILIAS = {CategoriaElemento.ALCALINO, CategoriaElemento.ALCALINOTERREO,
            CategoriaElemento.TRANSICION, CategoriaElemento.OTRO_METAL, CategoriaElemento.METALOIDE,
            CategoriaElemento.NO_METAL, CategoriaElemento.HALOGENO, CategoriaElemento.GAS_NOBLE};
    private static final String ROBI = "Robi-118";

    private final CatalogoElementos catalogo;

    public ContenidoMundo3(CatalogoElementos catalogo) { this.catalogo = catalogo; }

    @Override public String id() { return "mundo3"; }

    @Override public String titulo() { return "MUNDO 3: EXPLORACIÓN PERIÓDICA"; }

    @Override
    public List<Dialogo> introduccion() {
        return Arrays.asList(
                new Dialogo(ROBI, "¡La Torre Periódica se desordenó! Los elementos perdieron su familia."),
                new Dialogo(ROBI, "La tabla periódica ordena los elementos por número atómico: las filas son períodos y las columnas son grupos."),
                new Dialogo(ROBI, "Arrastra cada elemento a la familia correcta. Fíjate en su grupo y en su período."),
                new Dialogo(ROBI, "Si te equivocas te diré qué distingue a cada familia. ¡Adelante!"));
    }

    @Override
    public List<Pregunta> resolucion() {
        Elemento cl = catalogo.porZ(17), na = catalogo.porZ(11);
        int valencia = ClasificadorPeriodico.electronesValencia(cl);
        List<Pregunta> lista = new ArrayList<>();
        lista.add(Pregunta.numerica("¿En qué grupo (columna) de la tabla periódica está el " + cl.nombre + " (" + cl.simbolo + ")?",
                cl.grupo, "El grupo es la columna. Busca la columna del " + cl.nombre + " en la tabla.",
                cl.nombre + " está en el grupo " + cl.grupo + ".")
                .conConfusion(cl.periodo, cl.periodo + " es su período (fila), no su grupo (columna)."));
        lista.add(Pregunta.numerica("¿En qué período (fila) está el " + na.nombre + " (" + na.simbolo + ")?",
                na.periodo, "El período es la fila horizontal. Cuenta las filas desde arriba.",
                na.nombre + " está en el período " + na.periodo + ".")
                .conConfusion(na.grupo, na.grupo + " es su grupo (columna), no su período (fila)."));
        int enPeriodo3 = ClasificadorPeriodico.delPeriodo(catalogo, 3).size();
        lista.add(Pregunta.numerica("¿Cuántos elementos tiene el período 3?", enPeriodo3,
                "Cuenta los elementos de la fila 3, desde el sodio hasta el argón.",
                "El período 3 va del Na (Z = 11) al Ar (Z = 18): " + enPeriodo3 + " elementos.")
                .conConfusion(18, "18 es la cantidad de grupos (columnas). Cuenta solo la fila 3."));
        lista.add(Pregunta.numerica("En los grupos 13 a 18, los electrones de valencia son: grupo − 10. ¿Cuántos tiene el cloro?",
                valencia, "Resta 10 al número del grupo del cloro.",
                "Cloro: grupo " + cl.grupo + " → " + cl.grupo + " − 10 = " + valencia + " electrones de valencia.")
                .conConfusion(cl.grupo, "17 es el grupo. Aplica la regla: grupo − 10."));
        int enGrupo1 = ClasificadorPeriodico.delGrupo(catalogo, 1).size();
        lista.add(Pregunta.numerica("¿Cuántos elementos tiene el grupo 1 (contando el hidrógeno)?", enGrupo1,
                "Cuenta los elementos de la primera columna, de arriba hacia abajo.",
                "Grupo 1: H, Li, Na, K, Rb, Cs y Fr = " + enGrupo1 + " elementos."));
        return lista;
    }

    @Override
    public List<PaginaEducativa> explicacion() {
        Elemento cl = catalogo.porZ(17);
        int[] capas = ConfiguracionElectronica.electronesPorCapa(17);
        int valencia = ClasificadorPeriodico.electronesValencia(cl);
        return Arrays.asList(
                new PaginaEducativa("CONCEPTO", "Una tabla con orden",
                        "La tabla periódica ordena los elementos de menor a mayor número atómico.",
                        "Al ordenarlos así, los elementos con propiedades parecidas quedan en la misma columna."),
                new PaginaEducativa("DEFINICIÓN", "Grupos, períodos y familias",
                        "Grupo: cada columna (1 a 18). Período: cada fila (1 a 7).",
                        "Familia: conjunto de elementos con propiedades parecidas, como los metales alcalinos o los halógenos.",
                        ClasificadorPeriodico.descripcionFamilia(CategoriaElemento.HALOGENO)),
                new PaginaEducativa("FÓRMULA, VARIABLES Y UNIDADES", "Dos reglas útiles",
                        "Período = número de capas con electrones del átomo.",
                        "Electrones de valencia = grupo − 10 (solo grupos 13 a 18); en los grupos 1 y 2 es igual al número del grupo.",
                        "Variables: grupo (1–18) y período (1–7). Son números enteros y no llevan unidades."),
                new PaginaEducativa("DATOS Y DESARROLLO PASO A PASO", "Ejemplo: cloro",
                        "Datos: Z = " + cl.numeroAtomico + ", grupo " + cl.grupo + ", período " + cl.periodo + ".",
                        "Capas: " + capasTexto(capas) + " → " + capas.length + " capas, por eso está en el período " + cl.periodo + ".",
                        "Valencia: " + cl.grupo + " − 10 = " + valencia + " electrones."),
                new PaginaEducativa("RESULTADO", "Lo que descubrimos del cloro",
                        "Cloro (Cl): halógeno del grupo 17 y período 3, con " + valencia + " electrones de valencia.",
                        "Los halógenos son muy reactivos y forman sales con los metales."),
                new PaginaEducativa("APLICACIÓN EN LA VIDA REAL", "Predecir con la tabla",
                        "Saber la posición de un elemento permite anticipar cómo se comporta.",
                        cl.nombre + ": " + cl.aplicaciones));
    }

    private static String capasTexto(int[] capas) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < capas.length; i++) sb.append(i > 0 ? ", " : "").append(capas[i]);
        return sb.toString();
    }

    @Override
    public List<Pregunta> evaluacion() {
        Elemento na = catalogo.porZ(11), ca = catalogo.porZ(20);
        int valenciaCa = ClasificadorPeriodico.electronesValencia(ca);
        List<Pregunta> lista = new ArrayList<>();
        lista.add(Pregunta.opciones("¿Cómo se llama cada columna de la tabla periódica?",
                new String[]{"Período", "Grupo", "Capa", "Masa"}, 1,
                new String[]{"El período es cada fila horizontal.", null,
                        "La capa es un nivel de energía del átomo, no una parte de la tabla.",
                        "La masa es una propiedad del átomo, no una columna."},
                "Las columnas se llaman grupos."));
        lista.add(Pregunta.opciones("¿Qué indica el período de un elemento?",
                new String[]{"Su número de electrones de valencia", "Cuántas capas con electrones tiene", "Cuántos neutrones tiene", "Su masa atómica"}, 1,
                new String[]{"La valencia se relaciona con el grupo, no con el período.", null,
                        "Los neutrones no determinan la posición en la tabla.",
                        "La masa aumenta en general, pero no define el período."},
                "El período coincide con el número de capas con electrones."));
        lista.add(Pregunta.opciones("¿Por qué los gases nobles casi no reaccionan?",
                new String[]{"Son metales muy duros", "Son radiactivos", "Su última capa está completa", "Tienen 1 electrón de valencia"}, 2,
                new String[]{"Los gases nobles no son metales duros.", "La mayoría de los gases nobles no es radiactiva.", null,
                        "Tener 1 electrón de valencia es propio de los metales alcalinos, muy reactivos."},
                ClasificadorPeriodico.descripcionFamilia(CategoriaElemento.GAS_NOBLE)));
        lista.add(Pregunta.opciones("¿A qué familia pertenece el " + na.nombre.toLowerCase() + " (" + na.simbolo + ")?",
                new String[]{CategoriaElemento.HALOGENO.etiqueta(), na.categoria.etiqueta(), CategoriaElemento.GAS_NOBLE.etiqueta(), CategoriaElemento.METALOIDE.etiqueta()}, 1,
                new String[]{"Esa familia: " + ClasificadorPeriodico.descripcionFamilia(CategoriaElemento.HALOGENO), null,
                        "Esa familia: " + ClasificadorPeriodico.descripcionFamilia(CategoriaElemento.GAS_NOBLE),
                        "Esa familia: " + ClasificadorPeriodico.descripcionFamilia(CategoriaElemento.METALOIDE)},
                na.nombre + " está en el grupo " + na.grupo + ": " + na.categoria.etiqueta() + "."));
        lista.add(Pregunta.opciones("El calcio (Ca) está en el grupo " + ca.grupo + ". ¿Cuántos electrones de valencia tiene?",
                new String[]{"1", Integer.toString(valenciaCa), "8", Integer.toString(ca.numeroAtomico)}, 1,
                new String[]{"1 electrón de valencia corresponde al grupo 1.", null,
                        "8 es el máximo de la última capa en los gases nobles, no el del calcio.",
                        "20 es su número atómico (protones), no sus electrones de valencia."},
                "En el grupo 2 hay " + valenciaCa + " electrones de valencia."));
        return lista;
    }
}

package io.univalle.guardianes_demo.periodic;

import io.univalle.guardianes_demo.chemistry.CatalogoElementos;
import io.univalle.guardianes_demo.chemistry.CategoriaElemento;
import io.univalle.guardianes_demo.chemistry.Elemento;

import java.util.ArrayList;
import java.util.List;

/** Reglas de organización de la tabla periódica (grupos, períodos y familias). Java puro. */
public final class ClasificadorPeriodico {
    private static final int[] ELEMENTOS_POR_PERIODO = {2, 8, 8, 18, 18, 32, 32};

    private ClasificadorPeriodico() { }

    public static int elementosEnPeriodo(int periodo) {
        return ELEMENTOS_POR_PERIODO[periodo - 1];
    }

    /** Electrones de valencia para los grupos 1, 2 y 13–18; −1 si la regla simple no aplica (metales de transición y bloque f). */
    public static int electronesValencia(Elemento e) {
        if (e.numeroAtomico == 2) return 2;
        if (e.grupo == 1 || e.grupo == 2) return e.grupo;
        if (e.grupo >= 13 && e.grupo <= 18) return e.grupo - 10;
        return -1;
    }

    public static List<Elemento> delGrupo(CatalogoElementos catalogo, int grupo) {
        List<Elemento> lista = new ArrayList<>();
        for (int z = 1; z <= CatalogoElementos.TOTAL; z++) {
            if (catalogo.porZ(z).grupo == grupo) lista.add(catalogo.porZ(z));
        }
        return lista;
    }

    public static List<Elemento> delPeriodo(CatalogoElementos catalogo, int periodo) {
        List<Elemento> lista = new ArrayList<>();
        for (int z = 1; z <= CatalogoElementos.TOTAL; z++) {
            if (catalogo.porZ(z).periodo == periodo) lista.add(catalogo.porZ(z));
        }
        return lista;
    }

    public static String descripcionFamilia(CategoriaElemento categoria) {
        switch (categoria) {
            case ALCALINO: return "Grupo 1 (sin el hidrógeno). Metales blandos y muy reactivos con 1 electrón de valencia.";
            case ALCALINOTERREO: return "Grupo 2. Metales reactivos con 2 electrones de valencia.";
            case TRANSICION: return "Grupos 3 a 12. Metales duros, buenos conductores, que forman compuestos coloridos.";
            case OTRO_METAL: return "Metales de los grupos 13 a 16. Más blandos y con menor punto de fusión que los de transición.";
            case METALOIDE: return "Propiedades intermedias entre metales y no metales; varios son semiconductores.";
            case NO_METAL: return "Malos conductores del calor y la electricidad; pueden ser gases o sólidos quebradizos.";
            case HALOGENO: return "Grupo 17. Muy reactivos, con 7 electrones de valencia; forman sales con los metales.";
            case GAS_NOBLE: return "Grupo 18. Casi no reaccionan porque su última capa está completa.";
            case LANTANIDO: return "Serie del bloque f (Z = 57 a 71), conocida junto con Sc e Y como tierras raras.";
            default: return "Serie del bloque f (Z = 89 a 103). Todos sus elementos son radiactivos.";
        }
    }
}

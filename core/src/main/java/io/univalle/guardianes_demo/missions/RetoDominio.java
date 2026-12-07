package io.univalle.guardianes_demo.missions;

import io.univalle.guardianes_demo.chemistry.CategoriaElemento;
import io.univalle.guardianes_demo.chemistry.Elemento;
import io.univalle.guardianes_demo.periodic.ClasificadorPeriodico;

import java.util.ArrayList;
import java.util.List;

/** Preguntas que el estudiante debe responder para DOMINAR un elemento de la tabla periódica. Todo sale de los datos del catálogo. */
public final class RetoDominio {
    private RetoDominio() { }

    public static List<Pregunta> crear(Elemento e) {
        List<Pregunta> lista = new ArrayList<>();
        lista.add(Pregunta.numerica("¿Cuántos protones tiene un átomo de " + e.nombre + " (" + e.simbolo + ")?",
                e.numeroAtomico,
                "El número de protones es igual al número atómico: mira el número que aparece en la ficha.",
                "Protones = Z = " + e.numeroAtomico + "."));
        lista.add(Pregunta.numerica("¿En qué período de la tabla periódica está el " + e.nombre + "?",
                e.periodo,
                "El período es la fila horizontal de la tabla. Cuenta las filas desde arriba.",
                e.nombre + " está en el período " + e.periodo + "."));
        CategoriaElemento[] todas = CategoriaElemento.values();
        String[] opciones = new String[4];
        String[] confusiones = new String[4];
        int correcta = e.numeroAtomico % 4;
        int siguiente = e.categoria.ordinal();
        for (int i = 0; i < 4; i++) {
            if (i == correcta) {
                opciones[i] = e.categoria.etiqueta();
                continue;
            }
            do {
                siguiente = (siguiente + 3) % todas.length;
            } while (todas[siguiente] == e.categoria || yaUsada(opciones, todas[siguiente].etiqueta()));
            opciones[i] = todas[siguiente].etiqueta();
            confusiones[i] = "Esa clasificación describe otra familia: " + ClasificadorPeriodico.descripcionFamilia(todas[siguiente])
                    + " Revisa el grupo y el bloque del " + e.nombre + ".";
        }
        lista.add(Pregunta.opciones("¿A qué familia o clasificación pertenece el " + e.nombre + "?", opciones, correcta, confusiones,
                e.nombre + ": " + e.categoria.etiqueta() + ". " + ClasificadorPeriodico.descripcionFamilia(e.categoria)));
        return lista;
    }

    private static boolean yaUsada(String[] opciones, String etiqueta) {
        for (String o : opciones) if (etiqueta.equals(o)) return true;
        return false;
    }
}

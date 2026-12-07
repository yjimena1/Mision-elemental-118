package io.univalle.guardianes_demo;

import com.badlogic.gdx.Preferences;
import io.univalle.guardianes_demo.chemistry.*;
import io.univalle.guardianes_demo.input.*;
import io.univalle.guardianes_demo.missions.*;
import io.univalle.guardianes_demo.periodic.*;
import io.univalle.guardianes_demo.progress.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/**
 * Verificación automática de la lógica pura (sin LibGDX gráfico ni Android).
 * Ejecución: gradlew :core:verificar   (o java -cp ... io.univalle.guardianes_demo.AutoVerificacion ruta/assets)
 */
public final class AutoVerificacion {
    private static int fallos = 0, pruebas = 0;

    private static void ok(boolean condicion, String descripcion) {
        pruebas++;
        if (!condicion) { fallos++; System.out.println("FALLO: " + descripcion); }
    }

    public static void main(String[] args) throws Exception {
        String ruta = args.length > 0 ? args[0] : "assets";
        String csv = new String(Files.readAllBytes(Paths.get(ruta, "data", "elementos.csv")), StandardCharsets.UTF_8);
        CatalogoElementos cat = CatalogoElementos.desdeTexto(csv);

        // Catálogo
        ok(cat.total() == 118, "118 elementos");
        ok(cat.porSimbolo("Fe").numeroAtomico == 26, "Fe = 26");
        ok(cat.porSimbolo("Au").nombre.equals("Oro"), "Au = Oro");
        ok(cat.porZ(26).masaTexto().equals("55,845"), "masa Fe");
        ok(cat.porZ(43).masaTexto().equals("(98)"), "masa Tc como número másico");
        Set<String> simbolos = new HashSet<>();
        for (int z = 1; z <= 118; z++) simbolos.add(cat.porZ(z).simbolo);
        ok(simbolos.size() == 118, "símbolos únicos");

        // Configuración electrónica
        ok(cat.porZ(26).configuracionCompleta.equals("1s² 2s² 2p⁶ 3s² 3p⁶ 3d⁶ 4s²"), "Fe completa: " + cat.porZ(26).configuracionCompleta);
        ok(cat.porZ(26).configuracionAbreviada.equals("[Ar] 3d⁶ 4s²"), "Fe abreviada: " + cat.porZ(26).configuracionAbreviada);
        ok(cat.porZ(29).configuracionAbreviada.equals("[Ar] 3d¹⁰ 4s¹"), "Cu: " + cat.porZ(29).configuracionAbreviada);
        ok(cat.porZ(79).configuracionAbreviada.equals("[Xe] 4f¹⁴ 5d¹⁰ 6s¹"), "Au: " + cat.porZ(79).configuracionAbreviada);
        ok(cat.porZ(1).configuracionCompleta.equals("1s¹"), "H");
        ok(cat.porZ(10).configuracionAbreviada.equals("[He] 2s² 2p⁶"), "Ne: " + cat.porZ(10).configuracionAbreviada);
        ok(Arrays.equals(ConfiguracionElectronica.electronesPorCapa(26), new int[]{2, 8, 14, 2}), "capas Fe");
        ok(Arrays.equals(ConfiguracionElectronica.electronesPorCapa(11), new int[]{2, 8, 1}), "capas Na");
        for (int z = 1; z <= 118; z++) {
            int suma = 0;
            for (int n : ConfiguracionElectronica.electronesPorCapa(z)) suma += n;
            ok(suma == z, "suma de electrones por capa = Z para Z=" + z);
            int sumaOc = 0;
            for (int n : ConfiguracionElectronica.ocupacion(z)) sumaOc += n;
            ok(sumaOc == z, "suma de ocupación = Z para Z=" + z);
        }

        ok(Arrays.equals(ConfiguracionElectronica.electronesPorCapaIon(26, 24), new int[]{2, 8, 14}), "Fe2+ capas");
        ok(ConfiguracionElectronica.completaIon(26, 24).equals("1s² 2s² 2p⁶ 3s² 3p⁶ 3d⁶"), "Fe2+ config: " + ConfiguracionElectronica.completaIon(26, 24));
        ok(Arrays.equals(ConfiguracionElectronica.electronesPorCapaIon(17, 18), new int[]{2, 8, 8}), "Cl- capas");
        ok(Arrays.equals(ConfiguracionElectronica.electronesPorCapaIon(11, 10), new int[]{2, 8}), "Na+ capas");
        ok(ConfiguracionElectronica.completaIon(26, 26).equals(ConfiguracionElectronica.completa(26)), "ion neutro = átomo");

        // Grupos, períodos y posiciones coherentes con el catálogo
        boolean[][] ocupado = new boolean[LayoutTabla.FILAS_TOTALES + 1][LayoutTabla.COLUMNAS + 1];
        for (int z = 1; z <= 118; z++) {
            Elemento e = cat.porZ(z);
            int f = LayoutTabla.fila(z), c = LayoutTabla.columna(z);
            ok(!ocupado[f][c], "celda única para Z=" + z);
            ocupado[f][c] = true;
            if (e.grupo != 0) ok(c == e.grupo, "columna = grupo para Z=" + z);
            if (e.grupo != 0) ok(f == e.periodo, "fila = período para Z=" + z);
        }
        int total = 0;
        for (int p = 1; p <= 7; p++) {
            int n = ClasificadorPeriodico.delPeriodo(cat, p).size();
            ok(n == ClasificadorPeriodico.elementosEnPeriodo(p), "elementos del período " + p + " = " + n);
            total += n;
        }
        ok(total == 118, "períodos suman 118");
        ok(ClasificadorPeriodico.electronesValencia(cat.porZ(17)) == 7, "valencia Cl");
        ok(ClasificadorPeriodico.electronesValencia(cat.porZ(2)) == 2, "valencia He");
        ok(ClasificadorPeriodico.electronesValencia(cat.porZ(26)) == -1, "valencia Fe no aplica");

        // Cálculos atómicos (hierro-56)
        Atomo fe = Atomo.neutroDeIsotopo(26, 56);
        ok(fe.protones == 26 && fe.neutrones == 30 && fe.electrones == 26, "Fe-56 = 26/30/26");
        ok(fe.numeroMasico() == 56 && fe.esNeutro(), "A y neutralidad");
        ok(CalculadoraAtomica.validar(fe, 26, 30, 26).correcto(), "validación correcta");
        ResultadoValidacion r = CalculadoraAtomica.validar(fe, 26, 28, 27);
        ok(!r.correcto() && r.protonesCorrectos && !r.neutronesCorrectos && !r.electronesCorrectos, "validación con errores");
        ok(r.mensaje.contains("Faltan 2 neutrones") && r.mensaje.contains("Sobran 1 electrones"), "mensaje de error: " + r.mensaje);
        ok(CalculadoraAtomica.carga(26, 24) == 2, "Fe2+");
        ok(CalculadoraAtomica.describirCarga(-1).startsWith("anión"), "anión");
        ok(CalculadoraAtomica.notacionIsotopo(cat.porZ(26), 56).equals("Fe-56"), "notación");

        // Misiones: todas las respuestas correctas deben pasar y las incorrectas no
        for (ContenidoMision m : Arrays.asList(new ContenidoMundo1(cat), new ContenidoMundo2(cat), new ContenidoMundo3(cat), new ContenidoMundo4(cat))) {
            ok(m.introduccion().size() >= 3, m.id() + " intro");
            ok(m.explicacion().size() >= 5, m.id() + " páginas");
            ok(m.resolucion().size() >= 4, m.id() + " resolución");
            ok(m.evaluacion().size() == 5, m.id() + " evaluación");
            FlujoMision f = new FlujoMision(m);
            while (f.etapa() == EtapaMision.INTRODUCCION) f.avanzarDialogo();
            ok(f.etapa() == EtapaMision.EXPERIMENTACION, "experimentación");
            f.completarExperimentacion();
            while (f.enPreguntas()) {
                Pregunta p = f.preguntaActual();
                int incorrecto = p.numerica ? p.respuesta + 1000 : (p.correcta + 1) % p.opciones.length;
                ok(!f.responder(incorrecto), m.id() + " respuesta incorrecta rechazada");
                ok(p.retroalimentacionError(incorrecto) != null && !p.retroalimentacionError(incorrecto).isEmpty(), "hay retroalimentación");
                ok(f.responder(p.numerica ? p.respuesta : p.correcta), m.id() + " respuesta correcta aceptada");
                f.continuarDespuesDeAcertar();
                if (f.etapa() == EtapaMision.EXPLICACION) while (f.etapa() == EtapaMision.EXPLICACION) f.paginaSiguiente();
            }
            ok(f.completada(), m.id() + " completada");
            ok(f.errores() == m.resolucion().size() + m.evaluacion().size(), m.id() + " errores contados");
            ok(f.estrellas() == 1, m.id() + " estrellas con muchos errores");
        }
        // Mundo 3: cada tarjeta pertenece exactamente a una familia de destino y las respuestas salen de los datos
        Set<Integer> zTarjetas = new HashSet<>();
        for (int z : ContenidoMundo3.Z_TARJETAS) {
            zTarjetas.add(z);
            int coincidencias = 0;
            for (CategoriaElemento c : ContenidoMundo3.FAMILIAS) if (cat.porZ(z).categoria == c) coincidencias++;
            ok(coincidencias == 1, "tarjeta Z=" + z + " tiene una familia de destino");
        }
        ok(zTarjetas.size() == 8 && ContenidoMundo3.FAMILIAS.length == 8, "8 tarjetas y 8 familias");
        ContenidoMundo3 m3 = new ContenidoMundo3(cat);
        ok(m3.resolucion().get(0).respuesta == 17 && m3.resolucion().get(1).respuesta == 3 && m3.resolucion().get(2).respuesta == 8
                && m3.resolucion().get(3).respuesta == 7 && m3.resolucion().get(4).respuesta == 7, "respuestas Mundo 3");
        // Mundo 4: el elemento correcto de cada pedido tiene la clave en sus aplicaciones y los distractores no
        for (int i = 0; i < ContenidoMundo4.PEDIDOS.length; i++) {
            ContenidoMundo4.Pedido p = ContenidoMundo4.PEDIDOS[i];
            ok(cat.porZ(p.zCorrecto).aplicaciones.toLowerCase().contains(p.clave.toLowerCase()), "pedido " + p.objeto + ": clave en el elemento correcto");
            Set<Integer> opciones = new HashSet<>();
            int[] z = ContenidoMundo4.opcionesDe(i);
            for (int k = 0; k < 4; k++) {
                opciones.add(z[k]);
                if (z[k] != p.zCorrecto) ok(!cat.porZ(z[k]).aplicaciones.toLowerCase().contains(p.clave.toLowerCase()), "pedido " + p.objeto + ": distractor Z=" + z[k] + " no tiene la clave");
            }
            ok(opciones.size() == 4 && z[ContenidoMundo4.posicionCorrecta(i)] == p.zCorrecto, "pedido " + p.objeto + ": 4 opciones distintas");
        }
        ContenidoMundo4 m4 = new ContenidoMundo4(cat);
        ok(m4.resolucion().get(0).respuesta == 2 && m4.resolucion().get(1).respuesta == 110 && m4.resolucion().get(2).respuesta == 112
                && m4.resolucion().get(3).respuesta == 32 && m4.resolucion().get(4).respuesta == 18, "respuestas Mundo 4");
        ok(CalculadoraAtomica.masaFormula(new int[]{1, 16}, new int[]{2, 1}) == 18, "masa del agua");

        // Valores clave de las preguntas
        ContenidoMundo1 m1 = new ContenidoMundo1(cat);
        ok(m1.resolucion().get(3).respuesta == 30, "pregunta Fe-56 neutrones = 30");
        ok(m1.resolucion().get(2).respuesta == 6, "C-12 neutrones = 6");
        ok(m1.resolucion().get(4).respuesta == 79, "Au electrones = 79");
        ContenidoMundo2 m2 = new ContenidoMundo2(cat);
        ok(m2.resolucion().get(0).respuesta == 56 && m2.resolucion().get(1).respuesta == 24
                && m2.resolucion().get(2).respuesta == 2 && m2.resolucion().get(3).respuesta == 2, "respuestas Mundo 2");
        ok(SistemaEstrellas.calcular(0) == 3 && SistemaEstrellas.calcular(1) == 3 && SistemaEstrellas.calcular(3) == 2 && SistemaEstrellas.calcular(9) == 1, "estrellas");

        // Convertidor de postura
        ConvertidorPostura cp = new ConvertidorPostura();
        PuntoCorporal hi = new PuntoCorporal(0.40f, 0.40f, 0.9f), hd = new PuntoCorporal(0.60f, 0.40f, 0.9f);
        ControlManos arriba = null;
        for (int i = 0; i < 5; i++) arriba = cp.convertir(hi, hd, null, null, new PuntoCorporal(0.42f, 0.20f, 0.9f), new PuntoCorporal(0.58f, 0.20f, 0.9f));
        ok(arriba.utilizable() && arriba.altura == ControlManos.ZonaAltura.ARRIBA && arriba.alturaNormalizada > 0.5f, "manos arriba");
        cp.reiniciar();
        ControlManos pecho = null;
        for (int i = 0; i < 5; i++) pecho = cp.convertir(hi, hd, null, null, new PuntoCorporal(0.46f, 0.50f, 0.9f), new PuntoCorporal(0.54f, 0.50f, 0.9f));
        ok(pecho.altura == ControlManos.ZonaAltura.PECHO && pecho.lateral == ControlManos.ZonaLateral.CENTRO, "manos al pecho");
        cp.reiniciar();
        ControlManos abajo = null;
        for (int i = 0; i < 5; i++) abajo = cp.convertir(hi, hd, null, null, new PuntoCorporal(0.40f, 0.85f, 0.9f), new PuntoCorporal(0.60f, 0.85f, 0.9f));
        ok(abajo.altura == ControlManos.ZonaAltura.ABAJO && abajo.alturaNormalizada < -0.5f, "manos abajo");
        cp.reiniciar();
        ControlManos der = null, izq = null;
        for (int i = 0; i < 6; i++) der = cp.convertir(hi, hd, null, null, new PuntoCorporal(0.68f, 0.52f, 0.9f), new PuntoCorporal(0.80f, 0.52f, 0.9f));
        ok(der.lateral == ControlManos.ZonaLateral.DERECHA && der.lateralNormalizado > 0.5f, "manos a la derecha");
        cp.reiniciar();
        for (int i = 0; i < 6; i++) izq = cp.convertir(hi, hd, null, null, new PuntoCorporal(0.20f, 0.52f, 0.9f), new PuntoCorporal(0.32f, 0.52f, 0.9f));
        ok(izq.lateral == ControlManos.ZonaLateral.IZQUIERDA && izq.lateralNormalizado < -0.5f, "manos a la izquierda");
        ok(!cp.convertir(null, null, null, null, null, null).personaDetectada, "ausencia de persona");
        ok(!cp.convertir(new PuntoCorporal(0.4f, 0.4f, 0.2f), hd, null, null, null, null).personaDetectada, "hombro poco confiable");
        ControlManos sinManos = cp.convertir(hi, hd, null, null, null, null);
        ok(sinManos.personaDetectada && !sinManos.manosDetectadas && !sinManos.utilizable(), "persona sin manos visibles");
        cp.reiniciar();
        ControlManos porCodo = null;
        for (int i = 0; i < 5; i++) porCodo = cp.convertir(hi, hd, new PuntoCorporal(0.40f, 0.20f, 0.9f), new PuntoCorporal(0.60f, 0.20f, 0.9f), null, null);
        ok(porCodo.utilizable(), "mano estimada desde el codo cuando la muñeca falta");

        // Progreso con preferencias simuladas
        MapaPreferencias prefs = new MapaPreferencias();
        ProgresoJugador pj = new ProgresoJugador(prefs);
        ok(pj.descubrir(26) && !pj.descubrir(26), "descubrir una sola vez");
        ok(pj.dominar(79) && pj.estaDescubierto(79) && pj.estaDominado(79), "dominar descubre");
        pj.completarMision(ProgresoJugador.MISION_MUNDO_1, 2);
        pj.completarMision(ProgresoJugador.MISION_MUNDO_1, 1);
        ok(pj.estrellas(ProgresoJugador.MISION_MUNDO_1) == 2, "se conserva la mejor puntuación");
        ok(pj.mundoDesbloqueado(2) && !pj.mundoDesbloqueado(3) && !pj.mundoDesbloqueado(4), "mundos desbloqueados");
        pj.completarMision(ProgresoJugador.MISION_MUNDO_2, 3);
        ok(pj.mundoDesbloqueado(3) && !pj.mundoDesbloqueado(4) && pj.tieneInsignia(Insignia.TRES_ESTRELLAS), "mundo 3 abierto tras el 2");
        pj.completarMision(ProgresoJugador.MISION_MUNDO_3, 1);
        ok(pj.mundoDesbloqueado(4) && pj.misionesCompletadas() == 3 && pj.totalEstrellas() == 6, "mundo 4 abierto tras el 3; estrellas totales");
        pj.sumarExperiencia(250); pj.sumarMonedas(30); pj.registrarEvaluacion();
        ProgresoJugador recargado = new ProgresoJugador(prefs);
        ok(recargado.estaDescubierto(26) && recargado.estaDominado(79) && !recargado.estaDominado(26), "persistencia de elementos");
        ok(recargado.experiencia() == 250 && recargado.nivel() == 2 && recargado.monedas() == 30 && recargado.evaluacionesRealizadas() == 1, "persistencia de xp/monedas/evaluaciones");
        ok(recargado.misionCompletada("mundo1") && recargado.tieneInsignia(Insignia.LABORATORIO_RECUPERADO), "misiones e insignias");
        recargado.reiniciar();
        ok(recargado.totalDescubiertos() == 0 && recargado.experiencia() == 0, "reinicio");

        System.out.println(pruebas + " comprobaciones, " + fallos + " fallos.");
        if (fallos > 0) System.exit(1);
    }

    /** Implementación mínima de Preferences en memoria para probar el guardado sin LibGDX. */
    private static final class MapaPreferencias implements Preferences {
        private final Map<String, Object> datos = new HashMap<>();
        @Override public Preferences putBoolean(String k, boolean v) { datos.put(k, v); return this; }
        @Override public Preferences putInteger(String k, int v) { datos.put(k, v); return this; }
        @Override public Preferences putLong(String k, long v) { datos.put(k, v); return this; }
        @Override public Preferences putFloat(String k, float v) { datos.put(k, v); return this; }
        @Override public Preferences putString(String k, String v) { datos.put(k, v); return this; }
        @Override public Preferences put(Map<String, ?> v) { datos.putAll(v); return this; }
        @Override public boolean getBoolean(String k) { return getBoolean(k, false); }
        @Override public int getInteger(String k) { return getInteger(k, 0); }
        @Override public long getLong(String k) { return getLong(k, 0L); }
        @Override public float getFloat(String k) { return getFloat(k, 0f); }
        @Override public String getString(String k) { return getString(k, ""); }
        @Override public boolean getBoolean(String k, boolean d) { Object o = datos.get(k); return o == null ? d : (Boolean) o; }
        @Override public int getInteger(String k, int d) { Object o = datos.get(k); return o == null ? d : (Integer) o; }
        @Override public long getLong(String k, long d) { Object o = datos.get(k); return o == null ? d : (Long) o; }
        @Override public float getFloat(String k, float d) { Object o = datos.get(k); return o == null ? d : (Float) o; }
        @Override public String getString(String k, String d) { Object o = datos.get(k); return o == null ? d : (String) o; }
        @Override public Map<String, ?> get() { return datos; }
        @Override public boolean contains(String k) { return datos.containsKey(k); }
        @Override public void clear() { datos.clear(); }
        @Override public void remove(String k) { datos.remove(k); }
        @Override public void flush() { }
    }
}

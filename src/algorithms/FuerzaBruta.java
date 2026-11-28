package algorithms;

import model.*;
import java.util.*;

public class FuerzaBruta {

    private static final long TIMEOUT_NS = 60_000_000_000L; // 60 segundos

    /**
     * Versión 1.0 (Antes): Búsqueda exhaustiva pura sin poda por cota superior.
     */
    public static ResultadoRuta resolverSinPoda(Grafo g, int origen, int destino) {
        long inicio = System.nanoTime();
        boolean[] visitados = new boolean[g.numVertices];
        List<Integer> rutaActual = new ArrayList<>();
        List<Integer> mejorRuta = new ArrayList<>();
        double[] mejorCosto = { Double.POSITIVE_INFINITY };
        long[] estadosExplorados = { 0 };
        boolean[] abortado = { false };

        visitados[origen] = true;
        rutaActual.add(origen);

        explorarSinPoda(g, origen, destino, visitados, rutaActual, 0.0,
                        mejorRuta, mejorCosto, estadosExplorados, inicio, abortado);

        long tiempoNs = System.nanoTime() - inicio;
        if (abortado[0]) {
            return new ResultadoRuta(Collections.emptyList(), Double.POSITIVE_INFINITY, tiempoNs, estadosExplorados[0]);
        }
        return new ResultadoRuta(mejorRuta, mejorCosto[0], tiempoNs, estadosExplorados[0]);
    }

    private static void explorarSinPoda(Grafo g, int actual, int destino, boolean[] visitados,
                                        List<Integer> rutaActual, double costoActual,
                                        List<Integer> mejorRuta, double[] mejorCosto,
                                        long[] estadosExplorados, long inicio, boolean[] abortado) {
        if (abortado[0]) return;
        estadosExplorados[0]++;

        if ((estadosExplorados[0] & 0x3FFF) == 0 && (System.nanoTime() - inicio) > TIMEOUT_NS) {
            abortado[0] = true;
            return;
        }

        if (actual == destino) {
            if (costoActual < mejorCosto[0]) {
                mejorCosto[0] = costoActual;
                mejorRuta.clear();
                mejorRuta.addAll(rutaActual);
            }
            return;
        }

        for (Arista arista : g.adyacencia.get(actual)) {
            if (!visitados[arista.destino]) {
                visitados[arista.destino] = true;
                rutaActual.add(arista.destino);
                explorarSinPoda(g, arista.destino, destino, visitados, rutaActual,
                                costoActual + arista.peso, mejorRuta, mejorCosto,
                                estadosExplorados, inicio, abortado);
                rutaActual.remove(rutaActual.size() - 1);
                visitados[arista.destino] = false;
            }
        }
    }

    /**
     * Versión 2.0 (Después - Optimizada): Fuerza bruta con poda por cota superior
     * (Branch & Bound) y ordenamiento ascendente de aristas salientes.
     */
    public static ResultadoRuta resolverConPoda(Grafo g, int origen, int destino) {
        long inicio = System.nanoTime();
        boolean[] visitados = new boolean[g.numVertices];
        List<Integer> rutaActual = new ArrayList<>();
        List<Integer> mejorRuta = new ArrayList<>();
        double[] mejorCosto = { Double.POSITIVE_INFINITY };
        long[] estadosExplorados = { 0 };
        boolean[] abortado = { false };

        // Copia ordenada de listas de adyacencia para encontrar rápido una buena cota superior
        List<List<Arista>> adyOrdenada = new ArrayList<>(g.numVertices);
        for (int i = 0; i < g.numVertices; i++) {
            List<Arista> copia = new ArrayList<>(g.adyacencia.get(i));
            copia.sort(Comparator.comparingDouble(a -> a.peso));
            adyOrdenada.add(copia);
        }

        visitados[origen] = true;
        rutaActual.add(origen);

        explorarConPoda(adyOrdenada, origen, destino, visitados, rutaActual, 0.0,
                        mejorRuta, mejorCosto, estadosExplorados, inicio, abortado);

        long tiempoNs = System.nanoTime() - inicio;
        if (abortado[0]) {
            return new ResultadoRuta(Collections.emptyList(), Double.POSITIVE_INFINITY, tiempoNs, estadosExplorados[0]);
        }
        return new ResultadoRuta(mejorRuta, mejorCosto[0], tiempoNs, estadosExplorados[0]);
    }

    private static void explorarConPoda(List<List<Arista>> adyOrdenada, int actual, int destino,
                                        boolean[] visitados, List<Integer> rutaActual, double costoActual,
                                        List<Integer> mejorRuta, double[] mejorCosto,
                                        long[] estadosExplorados, long inicio, boolean[] abortado) {
        if (abortado[0]) return;

        // PODA POR COTA SUPERIOR: si el costo acumulado ya iguala o supera el mejor hallado, descartar rama
        if (costoActual >= mejorCosto[0]) {
            return;
        }

        estadosExplorados[0]++;
        if ((estadosExplorados[0] & 0x3FFF) == 0 && (System.nanoTime() - inicio) > TIMEOUT_NS) {
            abortado[0] = true;
            return;
        }

        if (actual == destino) {
            mejorCosto[0] = costoActual;
            mejorRuta.clear();
            mejorRuta.addAll(rutaActual);
            return;
        }

        for (Arista arista : adyOrdenada.get(actual)) {
            if (!visitados[arista.destino] && (costoActual + arista.peso < mejorCosto[0])) {
                visitados[arista.destino] = true;
                rutaActual.add(arista.destino);
                explorarConPoda(adyOrdenada, arista.destino, destino, visitados, rutaActual,
                                costoActual + arista.peso, mejorRuta, mejorCosto,
                                estadosExplorados, inicio, abortado);
                rutaActual.remove(rutaActual.size() - 1);
                visitados[arista.destino] = false;
            }
        }
    }
}
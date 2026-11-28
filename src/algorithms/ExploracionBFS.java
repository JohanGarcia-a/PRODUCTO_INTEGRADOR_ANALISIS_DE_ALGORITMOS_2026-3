package algorithms;

import model.*;
import java.util.*;

public class ExploracionBFS {

    /**
     * Estrategia Unidad 2: Búsqueda en Anchura (BFS).
     * Minimiza el número de saltos (tramos) y calcula el peso acumulado de la ruta.
     */
    public static ResultadoRuta resolver(Grafo g, int origen, int destino) {
        long inicioTiempo = System.nanoTime();
        int n = g.numVertices;
        boolean[] visitados = new boolean[n];
        int[] padre = new int[n];
        double[] pesoEntrada = new double[n];
        Arrays.fill(padre, -1);

        Queue<Integer> cola = new ArrayDeque<>();
        visitados[origen] = true;
        cola.offer(origen);
        boolean encontrado = false;

        while (!cola.isEmpty()) {
            int actual = cola.poll();
            if (actual == destino) {
                encontrado = true;
                break;
            }
            for (Arista arista : g.adyacencia.get(actual)) {
                if (!visitados[arista.destino]) {
                    visitados[arista.destino] = true;
                    padre[arista.destino] = actual;
                    pesoEntrada[arista.destino] = arista.peso;
                    cola.offer(arista.destino);
                }
            }
        }

        if (!encontrado) {
            return new ResultadoRuta(Collections.emptyList(), Double.POSITIVE_INFINITY, System.nanoTime() - inicioTiempo);
        }

        LinkedList<Integer> ruta = new LinkedList<>();
        double costoTotal = 0.0;
        for (int v = destino; v != -1; v = padre[v]) {
            ruta.addFirst(v);
            if (v != origen) {
                costoTotal += pesoEntrada[v];
            }
        }

        long tiempoNs = System.nanoTime() - inicioTiempo;
        return new ResultadoRuta(ruta, costoTotal, tiempoNs);
    }
}
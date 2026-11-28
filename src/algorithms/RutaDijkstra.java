package algorithms;

import model.*;
import java.util.*;

public class RutaDijkstra {

    private static class NodoDistancia implements Comparable<NodoDistancia> {
        final int vertice;
        final double distancia;

        NodoDistancia(int vertice, double distancia) {
            this.vertice = vertice;
            this.distancia = distancia;
        }

        @Override
        public int compareTo(NodoDistancia otro) {
            return Double.compare(this.distancia, otro.distancia);
        }
    }

    /**
     * Estrategia Extra Comparativa: Algoritmo de Dijkstra con cola de prioridad (Min-Heap).
     * Garantiza la ruta de costo mínimo global para pesos positivos.
     */
    public static ResultadoRuta resolver(Grafo g, int origen, int destino) {
        long inicioTiempo = System.nanoTime();
        int n = g.numVertices;
        double[] dist = new double[n];
        int[] padre = new int[n];
        boolean[] visitados = new boolean[n];

        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(padre, -1);
        dist[origen] = 0.0;

        PriorityQueue<NodoDistancia> pq = new PriorityQueue<>();
        pq.offer(new NodoDistancia(origen, 0.0));

        while (!pq.isEmpty()) {
            NodoDistancia actualObj = pq.poll();
            int actual = actualObj.vertice;

            if (visitados[actual]) continue;
            visitados[actual] = true;

            if (actual == destino) break;

            for (Arista arista : g.adyacencia.get(actual)) {
                if (!visitados[arista.destino] && dist[actual] + arista.peso < dist[arista.destino]) {
                    dist[arista.destino] = dist[actual] + arista.peso;
                    padre[arista.destino] = actual;
                    pq.offer(new NodoDistancia(arista.destino, dist[arista.destino]));
                }
            }
        }

        if (dist[destino] == Double.POSITIVE_INFINITY) {
            return new ResultadoRuta(Collections.emptyList(), Double.POSITIVE_INFINITY, System.nanoTime() - inicioTiempo);
        }

        LinkedList<Integer> ruta = new LinkedList<>();
        for (int v = destino; v != -1; v = padre[v]) {
            ruta.addFirst(v);
        }

        long tiempoNs = System.nanoTime() - inicioTiempo;
        return new ResultadoRuta(ruta, dist[destino], tiempoNs);
    }
}
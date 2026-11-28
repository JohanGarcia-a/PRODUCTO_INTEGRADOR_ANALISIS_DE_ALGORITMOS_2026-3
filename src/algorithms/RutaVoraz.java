package algorithms;

import model.*;
import java.util.*;

public class RutaVoraz {

    /**
     * Estrategia Unidad 3: Heurística Voraz del Vecino Más Cercano.
     * Selecciona en cada paso el vecino no visitado con menor peso inmediato sin retroceso.
     */
    public static ResultadoRuta resolver(Grafo g, int origen, int destino) {
        long inicioTiempo = System.nanoTime();
        boolean[] visitados = new boolean[g.numVertices];
        List<Integer> ruta = new ArrayList<>();

        int actual = origen;
        visitados[actual] = true;
        ruta.add(actual);
        double costoTotal = 0.0;

        while (actual != destino) {
            int mejorVecino = -1;
            double menorPeso = Double.POSITIVE_INFINITY;

            for (Arista arista : g.adyacencia.get(actual)) {
                if (!visitados[arista.destino] && arista.peso < menorPeso) {
                    menorPeso = arista.peso;
                    mejorVecino = arista.destino;
                }
            }

            if (mejorVecino == -1) {
                long tiempoNs = System.nanoTime() - inicioTiempo;
                return new ResultadoRuta(Collections.emptyList(), Double.POSITIVE_INFINITY, tiempoNs);
            }

            visitados[mejorVecino] = true;
            ruta.add(mejorVecino);
            costoTotal += menorPeso;
            actual = mejorVecino;
        }

        long tiempoNs = System.nanoTime() - inicioTiempo;
        return new ResultadoRuta(ruta, costoTotal, tiempoNs);
    }
}
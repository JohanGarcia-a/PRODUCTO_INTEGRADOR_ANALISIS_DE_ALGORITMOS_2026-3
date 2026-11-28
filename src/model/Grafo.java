package model;

import java.util.*;

public class Grafo {
    public final int numVertices;
    public final List<List<Arista>> adyacencia;

    public Grafo(int numVertices) {
        if (numVertices <= 0) {
            throw new IllegalArgumentException("El número de vértices debe ser positivo.");
        }
        this.numVertices = numVertices;
        this.adyacencia = new ArrayList<>(numVertices);
        for (int i = 0; i < numVertices; i++) {
            adyacencia.add(new ArrayList<>());
        }
    }

    public void agregarArista(int origen, int destino, double peso, boolean bidireccional) {
        if (origen < 0 || origen >= numVertices || destino < 0 || destino >= numVertices) {
            throw new IndexOutOfBoundsException("Vértice fuera de rango.");
        }
        if (peso <= 0) {
            throw new IllegalArgumentException("El peso debe ser estrictamente positivo.");
        }
        adyacencia.get(origen).add(new Arista(destino, peso));
        if (bidireccional) {
            adyacencia.get(destino).add(new Arista(origen, peso));
        }
    }

    public int contarAristas() {
        int total = 0;
        for (List<Arista> lista : adyacencia) {
            total += lista.size();
        }
        return total;
    }

    public boolean tienePesosInvalidos() {
        for (List<Arista> lista : adyacencia) {
            for (Arista a : lista) {
                if (a.peso <= 0 || Double.isNaN(a.peso)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Genera un grafo conexo disperso reproducible (m ≈ 4.5 * n aristas dirigidas)
     * garantizando siempre un camino base entre todos los nodos y agregando
     * conexiones aleatorias adicionales.
     */
    public static Grafo generarGrafoAleatorio(int n, long semilla) {
        Grafo g = new Grafo(n);
        Random rand = new Random(semilla);

        // 1. Espina dorsal conexa (0 -> 1 -> 2 -> ... -> n-1)
        for (int i = 0; i < n - 1; i++) {
            double peso = Math.round((1.0 + rand.nextDouble() * 19.0) * 100.0) / 100.0;
            g.agregarArista(i, i + 1, peso, true);
        }

        // 2. Aristas extra para alcanzar densidad dispersa (m ≈ 4.5 * n)
        int aristasObjetivo = (int) (n * 4.5);
        int intentos = 0;
        while (g.contarAristas() < aristasObjetivo && intentos < aristasObjetivo * 10) {
            int u = rand.nextInt(n);
            int v = rand.nextInt(n);
            if (u != v && !existeArista(g, u, v)) {
                double peso = Math.round((1.0 + rand.nextDouble() * 24.0) * 100.0) / 100.0;
                g.agregarArista(u, v, peso, false);
            }
            intentos++;
        }
        return g;
    }

    private static boolean existeArista(Grafo g, int u, int v) {
        for (Arista a : g.adyacencia.get(u)) {
            if (a.destino == v) return true;
        }
        return false;
    }
}
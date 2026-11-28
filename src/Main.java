import agent.AgenteReglas;
import agent.AgenteReglas.MetricaEstrategia;
import algorithms.*;
import benchmark.EvaluadorExperimental;
import benchmark.EvaluadorExperimental.Medicion;
import model.*;

import java.util.HashMap;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        // 1. Validación funcional con el mini-mapa de 5 nodos (0 = Almacén -> 4 =
        // Clínica)
        System.out.println("=== 1. VALIDACION FUNCIONAL EN GRAFO DE REPARTO (5 NODOS) ===");
        Grafo g5 = new Grafo(5);
        g5.agregarArista(0, 1, 10.0, true);
        g5.agregarArista(0, 2, 3.0, true);
        g5.agregarArista(2, 1, 2.0, true);
        g5.agregarArista(1, 3, 4.0, true);
        g5.agregarArista(2, 3, 9.0, true);
        g5.agregarArista(3, 4, 2.0, true);

        System.out.println("Fuerza Bruta (Podada) : " + FuerzaBruta.resolverConPoda(g5, 0, 4));
        System.out.println("BFS (Unidad 2)        : " + ExploracionBFS.resolver(g5, 0, 4));
        System.out.println("Voraz (Unidad 3)      : " + RutaVoraz.resolver(g5, 0, 4));
        System.out.println("Dijkstra (Extra)      : " + RutaDijkstra.resolver(g5, 0, 4));
        System.out.println();

        // 2. Pruebas de Validación del Agente Basado en Reglas (Sección 5.2)
        System.out.println("=== 2. VALIDACION DEL AGENTE BASADO EN REGLAS (SECCION 5.2) ===");

        // Escenario 1: Caso Normal (n=100, prioridad='optimo')
        Grafo g100 = Grafo.generarGrafoAleatorio(100, 42L);
        Map<String, MetricaEstrategia> metricas100 = obtenerMapaMetricas(g100, 0, 99);
        System.out.println(
                "--- ESCENARIO 1: Caso Normal (n=100, m=" + g100.contarAristas() + ", prioridad='optimo') ---");
        System.out.println(AgenteReglas.recomendarEstrategia(
                100, g100.contarAristas(), 0, 99, false, "optimo", 1024.0, metricas100));
        System.out.println();

        // Escenario 2: Caso Límite (n=1000, prioridad='velocidad', memoria muy
        // limitada)
        Grafo g1000 = Grafo.generarGrafoAleatorio(1000, 42L);
        Map<String, MetricaEstrategia> metricas1000 = obtenerMapaMetricas(g1000, 0, 999);
        System.out.println("--- ESCENARIO 2: Caso Límite (n=1000, m=" + g1000.contarAristas()
                + ", prioridad='velocidad', limiteMemoriaKB=1.0) ---");
        System.out.println(AgenteReglas.recomendarEstrategia(
                1000, g1000.contarAristas(), 0, 999, false, "velocidad", 1.0, metricas1000));
        System.out.println();

        // Escenario 3: Entrada Inválida (n=-5, pesos inválidos)
        System.out.println("--- ESCENARIO 3: Entrada Inválida (n=-5, m=10, tienePesosInvalidos=true) ---");
        System.out.println(AgenteReglas.recomendarEstrategia(
                -5, 10, 0, 4, true, "optimo", 512.0, metricas100));
    }

    private static Map<String, MetricaEstrategia> obtenerMapaMetricas(Grafo g, int origen, int destino) {
        Map<String, MetricaEstrategia> mapa = new HashMap<>();

        Medicion d = EvaluadorExperimental.medirEstrategia(RutaDijkstra::resolver, g, origen, destino);
        Medicion b = EvaluadorExperimental.medirEstrategia(ExploracionBFS::resolver, g, origen, destino);
        Medicion v = EvaluadorExperimental.medirEstrategia(RutaVoraz::resolver, g, origen, destino);

        double optBfs = Double.isInfinite(b.costo) ? 0.0 : (d.costo / b.costo) * 100.0;
        double optVoraz = Double.isInfinite(v.costo) ? 0.0 : (d.costo / v.costo) * 100.0;

        mapa.put("Dijkstra", new MetricaEstrategia(d.tiempoMedianaMs, d.memoriaKB, d.costo, 100.0));
        mapa.put("BFS", new MetricaEstrategia(b.tiempoMedianaMs, b.memoriaKB, b.costo, optBfs));
        mapa.put("Voraz", new MetricaEstrategia(v.tiempoMedianaMs, v.memoriaKB, v.costo, optVoraz));

        if (g.numVertices <= 12) {
            Medicion fb = EvaluadorExperimental.medirEstrategia(FuerzaBruta::resolverConPoda, g, origen, destino);
            mapa.put("FuerzaBrutaPodada", new MetricaEstrategia(fb.tiempoMedianaMs, fb.memoriaKB, fb.costo, 100.0));
        }

        return mapa;
    }
}
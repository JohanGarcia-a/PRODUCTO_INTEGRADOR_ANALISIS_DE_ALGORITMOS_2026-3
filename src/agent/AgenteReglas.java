package agent;

import java.util.Map;

public class AgenteReglas {

    public static class MetricaEstrategia {
        public final double tiempoMs;
        public final double memoriaKB;
        public final double costoRuta;
        public final double porcentajeOptimalidad;

        public MetricaEstrategia(double tiempoMs, double memoriaKB, double costoRuta, double porcentajeOptimalidad) {
            this.tiempoMs = tiempoMs;
            this.memoriaKB = memoriaKB;
            this.costoRuta = costoRuta;
            this.porcentajeOptimalidad = porcentajeOptimalidad;
        }
    }

    public static String recomendarEstrategia(
            int n, int m, int origen, int destino, boolean tienePesosInvalidos,
            String prioridad, double limiteMemoriaKB,
            Map<String, MetricaEstrategia> metricasReales) {

        // Regla R1: Validación de integridad de entrada
        if (n <= 0 || m < 0 || origen < 0 || origen >= n || destino < 0 || destino >= n || tienePesosInvalidos) {
            return "ERROR [Regla R1]: Entrada inválida. Verifique que n > 0, m >= 0, vértices en rango y pesos w(e) > 0.";
        }

        // Regla R2: Instancias pequeñas (exactitud exhaustiva podada)
        if (n <= 12) {
            MetricaEstrategia fb = metricasReales.get("FuerzaBrutaPodada");
            if (fb != null) {
                return String.format(
                    "RECOMENDACIÓN [Regla R2]: Fuerza Bruta con Poda.\n" +
                    "Justificación: Para n=%d nodos, la búsqueda podada resuelve en %.4f ms (memoria: %.2f KB) garantizando 100%% de optimalidad.",
                    n, fb.tiempoMs, fb.memoriaKB
                );
            }
        }

        // Regla R3: Prioridad por menor cantidad de tramos/saltos
        if ("saltos".equalsIgnoreCase(prioridad)) {
            MetricaEstrategia bfs = metricasReales.get("BFS");
            return String.format(
                "RECOMENDACIÓN [Regla R3]: Exploración BFS.\n" +
                "Justificación: Con n=%d nodos y prioridad de menor número de tramos, BFS ejecuta en %.4f ms usando %.2f KB.",
                n, bfs.tiempoMs, bfs.memoriaKB
            );
        }

        MetricaEstrategia dijkstra = metricasReales.get("Dijkstra");
        MetricaEstrategia voraz = metricasReales.get("Voraz");

        // Regla R4: Prioridad velocidad extrema o restricción estricta de memoria
        if ("velocidad".equalsIgnoreCase(prioridad) || limiteMemoriaKB < dijkstra.memoriaKB) {
            return String.format(
                "RECOMENDACIÓN [Regla R4]: Heurística Voraz (Vecino Más Cercano).\n" +
                "Justificación: Con n=%d nodos, Voraz responde en %.4f ms con %.2f KB (optimalidad medida: %.1f%%), evitando el costo adicional del Min-Heap.",
                n, voraz.tiempoMs, voraz.memoriaKB, voraz.porcentajeOptimalidad
            );
        }

        // Regla R5: Escalabilidad con optimalidad garantizada (caso por defecto para n > 12)
        return String.format(
            "RECOMENDACIÓN [Regla R5]: Algoritmo de Dijkstra (Min-Heap).\n" +
            "Justificación: Para n=%d nodos y prioridad '%s', Fuerza Bruta es intratable O(n!). " +
            "Según las mediciones del sistema, Dijkstra obtiene 100%% de optimalidad en %.4f ms consumiendo %.2f KB.",
            n, prioridad, dijkstra.tiempoMs, dijkstra.memoriaKB
        );
    }
}
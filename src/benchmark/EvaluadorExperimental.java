package benchmark;

import algorithms.*;
import model.*;

import java.io.*;
import java.util.*;

public class EvaluadorExperimental {

    private static final int REPETICIONES = 30;
    private static final int WARMUP = 5;

    @FunctionalInterface
    public interface AlgoritmoRuta {
        ResultadoRuta ejecutar(Grafo g, int origen, int destino);
    }

    public static class Medicion {
        public final double tiempoMedianaMs;
        public final double memoriaKB;
        public final double costo;
        public final long estados;

        public Medicion(double tiempoMedianaMs, double memoriaKB, double costo, long estados) {
            this.tiempoMedianaMs = tiempoMedianaMs;
            this.memoriaKB = memoriaKB;
            this.costo = costo;
            this.estados = estados;
        }
    }

    public static Medicion medirEstrategia(AlgoritmoRuta alg, Grafo g, int origen, int destino) {
        // Warm-up JVM
        for (int i = 0; i < WARMUP; i++) {
            ResultadoRuta r = alg.ejecutar(g, origen, destino);
            if (r.tiempoNs > 5_000_000_000L)
                break;
        }

        double[] tiemposMs = new double[REPETICIONES];
        ResultadoRuta ultimo = null;

        for (int i = 0; i < REPETICIONES; i++) {
            ultimo = alg.ejecutar(g, origen, destino);
            tiemposMs[i] = ultimo.getTiempoMs();
            if (ultimo.tiempoNs > 10_000_000_000L) {
                Arrays.fill(tiemposMs, ultimo.getTiempoMs());
                break;
            }
        }

        Arrays.sort(tiemposMs);
        double medianaMs = tiemposMs[REPETICIONES / 2];

        // Medición precisa en bytes asignados por el hilo actual
        double memKB = medirBytesAsignadosHilo(alg, g, origen, destino) / 1024.0;

        return new Medicion(medianaMs, memKB, ultimo.costoTotal, ultimo.nodosExplorados);
    }

    private static long medirBytesAsignadosHilo(AlgoritmoRuta alg, Grafo g, int origen, int destino) {
        java.lang.management.ThreadMXBean baseBean = java.lang.management.ManagementFactory.getThreadMXBean();
        if (baseBean instanceof com.sun.management.ThreadMXBean sunBean) {
            if (!sunBean.isThreadAllocatedMemoryEnabled()) {
                sunBean.setThreadAllocatedMemoryEnabled(true);
            }
            long idHilo = Thread.currentThread().threadId();
            long bytesAntes = sunBean.getThreadAllocatedBytes(idHilo);
            alg.ejecutar(g, origen, destino);
            long bytesDespues = sunBean.getThreadAllocatedBytes(idHilo);
            long diff = bytesDespues - bytesAntes;
            if (diff > 0)
                return diff;
        }
        return 1024L;
    }

    public static void main(String[] args) {
        System.out.println("=========================================================================");
        System.out.println("  ROUTEOPTIMA - EVALUACION EXPERIMENTAL Y BENCHMARK EN JAVA");
        System.out.println("=========================================================================");
        System.out.println("SO: " + System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ")");
        System.out.println("Java JDK: " + System.getProperty("java.version") + " | Procesadores: "
                + Runtime.getRuntime().availableProcessors());
        System.out.println();

        // ---------------------------------------------------------------------
        // PARTE A: COMPARATIVA ANTES VS DESPUÉS (SECCIÓN 4.3)
        // ---------------------------------------------------------------------
        int nOpt = 14;
        Grafo gOpt = Grafo.generarGrafoAleatorio(nOpt, 42L);
        System.out.println("--- SECCION 4.3: OPTIMIZACION ANTES VS. DESPUES (n = " + nOpt + ", m = "
                + gOpt.contarAristas() + ") ---");

        Medicion fbV1 = medirEstrategia(FuerzaBruta::resolverSinPoda, gOpt, 0, nOpt - 1);
        Medicion fbV2 = medirEstrategia(FuerzaBruta::resolverConPoda, gOpt, 0, nOpt - 1);

        double mejoraTiempo = ((fbV2.tiempoMedianaMs - fbV1.tiempoMedianaMs) / fbV1.tiempoMedianaMs) * 100.0;
        double mejoraEstados = ((double) (fbV2.estados - fbV1.estados) / fbV1.estados) * 100.0;

        System.out.printf("v1.0 Sin Poda : Tiempo = %.4f ms | Estados = %d | Costo = %.2f%n", fbV1.tiempoMedianaMs,
                fbV1.estados, fbV1.costo);
        System.out.printf("v2.0 Con Poda : Tiempo = %.4f ms | Estados = %d | Costo = %.2f%n", fbV2.tiempoMedianaMs,
                fbV2.estados, fbV2.costo);
        System.out.printf("Mejora        : Tiempo = %.2f%% | Estados descartados = %.2f%%%n%n", mejoraTiempo,
                mejoraEstados);

        // ---------------------------------------------------------------------
        // PARTE B: ESCALABILIDAD EN 5 TAMAÑOS CRECIENTES (SECCIÓN 6.2)
        // ---------------------------------------------------------------------
        int[] tamanos = { 10, 50, 100, 500, 1000 };
        new File("results").mkdirs();

        System.out.println("--- SECCION 6.2: TABLA DE ESCALABILIDAD ---");
        System.out.printf("%-6s | %-22s | %-12s | %-12s | %-12s | %-12s%n",
                "n", "Estrategia", "Tiempo (ms)", "Memoria (KB)", "Costo Ruta", "Optimalidad");
        System.out.println("-----------------------------------------------------------------------------------------");

        try (PrintWriter pw = new PrintWriter(new FileWriter("results/metricas.csv"))) {
            pw.println("n,m,estrategia,tiempo_ms,memoria_kb,costo_ruta,optimalidad_pct");

            for (int n : tamanos) {
                Grafo g = Grafo.generarGrafoAleatorio(n, 42L);
                int m = g.contarAristas();
                int origen = 0;
                int destino = n - 1;

                // Dijkstra es la referencia óptima global
                Medicion mDijkstra = medirEstrategia(RutaDijkstra::resolver, g, origen, destino);
                Medicion mBFS = medirEstrategia(ExploracionBFS::resolver, g, origen, destino);
                Medicion mVoraz = medirEstrategia(RutaVoraz::resolver, g, origen, destino);

                if (n <= 12) {
                    Medicion mFB = medirEstrategia(FuerzaBruta::resolverConPoda, g, origen, destino);
                    imprimirYGuardar(pw, n, m, "Fuerza Bruta (Podada)", mFB, mDijkstra.costo);
                } else {
                    System.out.printf("%-6d | %-22s | %-12s | %-12s | %-12s | %-12s%n",
                            n, "Fuerza Bruta (Podada)", "Timeout", "N/A", "N/A", "N/A");
                    pw.printf(Locale.US, "%d,%d,Fuerza Bruta (Podada),NaN,NaN,NaN,NaN%n", n, m);
                }

                imprimirYGuardar(pw, n, m, "BFS", mBFS, mDijkstra.costo);
                imprimirYGuardar(pw, n, m, "Voraz (Vecino+Cercano)", mVoraz, mDijkstra.costo);
                imprimirYGuardar(pw, n, m, "Dijkstra (Extra)", mDijkstra, mDijkstra.costo);
                System.out.println(
                        "-----------------------------------------------------------------------------------------");
            }
            System.out.println("\nResultados exportados exitosamente a: results/metricas.csv");
        } catch (IOException e) {
            System.err.println("Error al escribir CSV: " + e.getMessage());
        }
    }

    private static void imprimirYGuardar(PrintWriter pw, int n, int m, String nombre, Medicion med,
            double costoOptimo) {
        String costoStr;
        String optStr;
        double optPct;

        if (Double.isInfinite(med.costo)) {
            costoStr = "INF";
            optStr = "0.0%";
            optPct = 0.0;
        } else {
            costoStr = String.format(Locale.US, "%.2f", med.costo);
            optPct = (costoOptimo / med.costo) * 100.0;
            optStr = String.format(Locale.US, "%.1f%%", optPct);
        }

        System.out.printf(Locale.US, "%-6d | %-22s | %-12.4f | %-12.2f | %-12s | %-12s%n",
                n, nombre, med.tiempoMedianaMs, med.memoriaKB, costoStr, optStr);

        pw.printf(Locale.US, "%d,%d,%s,%.4f,%.2f,%s,%.2f%n",
                n, m, nombre, med.tiempoMedianaMs, med.memoriaKB, costoStr, optPct);
    }
}
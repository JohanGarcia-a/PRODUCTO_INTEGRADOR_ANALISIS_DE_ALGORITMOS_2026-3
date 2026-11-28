package model;

import java.util.List;

public class ResultadoRuta {
    public final List<Integer> ruta;
    public final double costoTotal;
    public final long tiempoNs;
    public final long nodosExplorados;

    public ResultadoRuta(List<Integer> ruta, double costoTotal, long tiempoNs) {
        this(ruta, costoTotal, tiempoNs, 0);
    }

    public ResultadoRuta(List<Integer> ruta, double costoTotal, long tiempoNs, long nodosExplorados) {
        this.ruta = ruta;
        this.costoTotal = costoTotal;
        this.tiempoNs = tiempoNs;
        this.nodosExplorados = nodosExplorados;
    }

    public double getTiempoMs() {
        return tiempoNs / 1_000_000.0;
    }

    @Override
    public String toString() {
        if (ruta == null || ruta.isEmpty() || Double.isInfinite(costoTotal)) {
            return String.format("Sin ruta (INF) | Tiempo: %.4f ms", getTiempoMs());
        }
        return String.format("Ruta: %s | Costo: %.2f | Tiempo: %.4f ms", ruta, costoTotal, getTiempoMs());
    }
}
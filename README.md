# OPTIRUTA — Sistema Comparativo de Optimización de Rutas

> **Producto Integrador Semestral • Análisis de Algoritmos (Semestre 2026-3)**  
> **Institución:** Universidad Autónoma de Tamaulipas (UAT) — Facultad de Ingeniería Tampico  
> **Carrera:** Ingeniería en Sistemas Computacionales  
> **Docente:** Muñoz Quintero Dante Adolfo  
> **Problemática Elegida:** Opción A — Planificación de rutas de reparto (Grafos y búsqueda de caminos)

---

## Descripción del Proyecto

**OPTIRUTA** es un sistema comparativo desarrollado en **Java (JDK 17+)** sin dependencias externas pesadas que modela, implementa y evalúa experimentalmente distintas estrategias algorítmicas para la planificación de rutas de reparto sobre grafos ponderados y dirigidos $G = (V, E, w)$.

El sistema contrasta el compromiso (*trade-off*) entre **tiempo de ejecución**, **consumo de memoria**, **calidad de la ruta obtenida (% de optimalidad)** y **escalabilidad**, integrando además un **Agente Basado en Reglas** determinista y auditable que recomienda la estrategia más conveniente a partir de métricas reales capturadas en tiempo de ejecución.

### Estrategias Implementadas
1. **Fuerza Bruta (`FuerzaBruta.java`):** Búsqueda exhaustiva de caminos simples ($O(n!)$) con versión inicial (`v1.0`) y versión optimizada mediante poda por cota superior / *Branch & Bound* (`v2.0`).
2. **Búsqueda en Anchura (`ExploracionBFS.java` — Unidad 2):** Exploración por niveles topológicos mediante cola FIFO `ArrayDeque` ($O(n + m)$).
3. **Heurística Voraz del Vecino Más Cercano (`RutaVoraz.java` — Unidad 3):** Construcción directa sin retroceso seleccionando la arista saliente de menor peso inmediato ($O(n + m)$ en grafos dispersos).
4. **Algoritmo de Dijkstra (`RutaDijkstra.java` — Extra comparativo):** Camino de costo mínimo global mediante relajación de aristas y montículo binario `PriorityQueue` ($O((n + m)\log n)$).

---

## Estructura del Repositorio

```text
Analisis_de_Algoritmos/
├── bin/                                    # Archivos compilados (.class)
├── results/
│   └── metricas.csv                        # Resultados experimentales exportados automáticamente
├── src/
│   ├── model/
│   │   ├── Arista.java                     # Representación de tramo vial dirigido (destino, peso)
│   │   ├── Grafo.java                      # Lista de adyacencia y generador aleatorio con semilla fija
│   │   └── ResultadoRuta.java              # Encapsula ruta, costo total, tiempo (ns) y estados explorados
│   ├── algorithms/
│   │   ├── FuerzaBruta.java                # Estrategia Base: v1.0 sin poda y v2.0 con poda Branch & Bound
│   │   ├── ExploracionBFS.java             # Estrategia Unidad 2: Exploración BFS
│   │   ├── RutaVoraz.java                  # Estrategia Unidad 3: Heurística Voraz (Vecino Más Cercano)
│   │   └── RutaDijkstra.java               # Estrategia Extra: Camino mínimo global con Min-Heap
│   ├── agent/
│   │   └── AgenteReglas.java               # Módulo obligatorio de Agente Basado en Reglas (R1–R5)
│   ├── benchmark/
│   │   └── EvaluadorExperimental.java      # Suite de benchmarking (warm-up, mediana de 30 corridas, CSV)
│   └── Main.java                           # Demostración funcional y validación de escenarios del Agente
└── README.md                               # Documentación y guía de reproducibilidad

Requisitos y Reproducibilidad
Java Development Kit (JDK): Versión 17 o superior (probado en JDK 27.0.1.1).
Dependencias externas: Ninguna (100 % Java estándar).
Semilla experimental: seed = 42L para reproducción exacta de los grafos conexos dispersos .


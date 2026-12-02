package com.simgraph.algorithm;
import com.simgraph.dto.AlgorithmResponse;
import com.simgraph.model.ExecutionState;
import com.simgraph.model.GraphAdjacency;
import com.simgraph.model.Vertex;
import com.simgraph.model.ColorEnum;

import org.springframework.data.util.Pair;

import java.util.*;

public class CutVertices{

    /**
     * Función que calcula los puntos bajos cada vértice de forma recursiva
     * y encuentra los vértices de corte que no son la raíz.
     * @param step número de paso del algoritmo.
     * @param g gráfica que contiene al vértice v.
     * @param v Vértice al cual se le calcula el lowpoint.
     * @param t marcador del tiempo (timestamp).
     * @param steps guarda la ejecución del algoritmo.
     */
    private void lowpoint(int[] step, GraphAdjacency g, Vertex v, int[] t, List<ExecutionState> steps, List<int[]> bridges) {
        v.estado = ColorEnum.GRAY; // visitado por primera vez
        t[0]++;
        v.d = t[0];
        v.low = v.d; //Regla 1
        steps.add(snap(step[0]++, "Visitando "+v.toString(), g, bridges));

        for(Pair<Vertex, Integer> par : v.adj){
            Vertex w = par.getFirst();
            if(w.estado == ColorEnum.WHITE){ // Tree edge (v,w)
                w.p = v;
                lowpoint(step, g, w, t, steps, bridges);
                if(w.low >= v.d && v.p != null){ // v es un vértice de corte (si no es la raíz).
                    v.estado = ColorEnum.GREEN; // los vértices de corte se marcan de verde
                    steps.add(snap(step[0]++, "Corte encontrado: "+v.toString(), g, bridges));

                    // Si w es un vértice de corte o es una hoja, entonces (v,w) es un puente.
                    if(w.estado == ColorEnum.GREEN || w.adj.size() == 1){
                        bridges.add(new int[]{v.id, w.id});
                        steps.add(snap(step[0]++, "Puente encontrado: ("+v.toString()+", "+w.toString()+")", g, bridges));
                    }
                }
                v.low = Math.min(v.low, w.low); //Regla 3
            }else{
                if(v.p != w){ // Back edge (v,w)
                    v.low = Math.min(v.low, w.d); //Regla 2
                }
            }
        }

        if(v.estado != ColorEnum.GREEN){
            v.estado = ColorEnum.BLACK; // Se han visitado todos los vecinos de v
            steps.add(snap(step[0]++, "Finalización de "+v.toString(), g, bridges));
        }
    }

    public AlgorithmResponse execute(GraphAdjacency graph, int source) {
        // Se asume gráfica conexa.
        List<ExecutionState> steps = new ArrayList<>();
        int[] stepNum = {0};
        int[] t = {0};
        List<int[]> bridges = new ArrayList<>();
        Vertex sourceVertex = graph.getVertex(source);
        lowpoint(stepNum, graph, sourceVertex, t, steps, bridges);

        //Si el vértice origen tiene más de un hijo significa que es de corte.
        int hijosSource = 0;
        for(Vertex v : graph.vertices.values()){
            if(v.p != null && v.p.equals(sourceVertex)){
                hijosSource++;
            }
        }

        if(hijosSource > 1){
            sourceVertex.estado = ColorEnum.GREEN;
            steps.add(snap(stepNum[0]++, "Corte encontrado: "+sourceVertex.toString(), graph, bridges));
        }
        return new AlgorithmResponse("Cut Vertices", steps, true, "Vértices de corte completado desde " + sourceVertex.toString());
    }

    // Toma de snapshot
    private ExecutionState snap(int step, String description, GraphAdjacency graph, List<int[]> bridges) {

        // Colores
        Map<Integer, String> colors = new HashMap<>();
        for(Vertex v : graph.vertices.values()){
            colors.put(v.id, v.estado.name().toLowerCase());
        }

        // Etiquetas
        Map<Integer, String> labels = new HashMap<>();
        for(Vertex v : graph.vertices.values()){
            labels.put(v.id, String.valueOf(v.d)+"/"+String.valueOf(v.low));
        }

        return new ExecutionState(
            step,
            description,
            colors,
            labels,
            List.of(),
            List.copyOf(bridges),
            Map.of());
    }
}


package com.example.saltis.pipeline_manager.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import org.springframework.stereotype.Service;

@Service
public class GraphService {

    public record DirectedEdge(String sourceNodeId, String targetNodeId) {
    }

    public boolean hasCycle(Collection<String> nodeIds, Collection<DirectedEdge> edges) {
        return topologicalSort(nodeIds, edges).size() != nodeIds.size();
    }

    public List<String> topologicalSort(Collection<String> nodeIds, Collection<DirectedEdge> edges) {
        Map<String, List<String>> adjacency = buildAdjacencyList(nodeIds, edges);
        Map<String, Integer> inDegree = new HashMap<>();
        for (String nodeId : nodeIds) {
            inDegree.put(nodeId, 0);
        }
        for (DirectedEdge edge : edges) {
            inDegree.merge(edge.targetNodeId(), 1, Integer::sum);
        }

        Queue<String> queue = new LinkedList<>();
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        List<String> order = new ArrayList<>();
        while (!queue.isEmpty()) {
            String node = queue.poll();
            order.add(node);
            for (String neighbor : adjacency.getOrDefault(node, List.of())) {
                inDegree.merge(neighbor, -1, Integer::sum);
                if (inDegree.get(neighbor) == 0) {
                    queue.add(neighbor);
                }
            }
        }
        return order;
    }

    private Map<String, List<String>> buildAdjacencyList(
            Collection<String> nodeIds, Collection<DirectedEdge> edges) {
        Map<String, List<String>> adjacency = new HashMap<>();
        for (String nodeId : nodeIds) {
            adjacency.put(nodeId, new ArrayList<>());
        }
        for (DirectedEdge edge : edges) {
            adjacency.get(edge.sourceNodeId()).add(edge.targetNodeId());
        }
        return adjacency;
    }
}

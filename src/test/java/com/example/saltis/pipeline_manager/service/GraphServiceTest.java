package com.example.saltis.pipeline_manager.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.saltis.pipeline_manager.service.GraphService.DirectedEdge;
import java.util.List;
import org.junit.jupiter.api.Test;

class GraphServiceTest {

    private final GraphService graphService = new GraphService();

    @Test
    void topologicalSort_returnsValidOrderForExampleGraph() {
        List<String> nodes = List.of("input", "filter", "enrich", "output");
        List<DirectedEdge> edges = List.of(
                new DirectedEdge("input", "filter"),
                new DirectedEdge("input", "enrich"),
                new DirectedEdge("filter", "output"),
                new DirectedEdge("enrich", "output"));

        List<String> order = graphService.topologicalSort(nodes, edges);

        assertThat(order).hasSize(4);
        assertThat(order.indexOf("input")).isLessThan(order.indexOf("filter"));
        assertThat(order.indexOf("input")).isLessThan(order.indexOf("enrich"));
        assertThat(order.indexOf("filter")).isLessThan(order.indexOf("output"));
        assertThat(order.indexOf("enrich")).isLessThan(order.indexOf("output"));
    }

    @Test
    void hasCycle_detectsCycle() {
        List<String> nodes = List.of("a", "b", "c");
        List<DirectedEdge> edges = List.of(
                new DirectedEdge("a", "b"),
                new DirectedEdge("b", "c"),
                new DirectedEdge("c", "a"));

        assertThat(graphService.hasCycle(nodes, edges)).isTrue();
    }

    @Test
    void hasCycle_returnsFalseForAcyclicGraph() {
        List<String> nodes = List.of("a", "b", "c");
        List<DirectedEdge> edges = List.of(
                new DirectedEdge("a", "b"),
                new DirectedEdge("b", "c"));

        assertThat(graphService.hasCycle(nodes, edges)).isFalse();
    }
}

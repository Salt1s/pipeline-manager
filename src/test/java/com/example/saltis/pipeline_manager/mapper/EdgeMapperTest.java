package com.example.saltis.pipeline_manager.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.saltis.pipeline_manager.dto.EdgeResponse;
import com.example.saltis.pipeline_manager.entity.EdgeEntity;
import com.example.saltis.pipeline_manager.entity.PipelineEntity;
import com.example.saltis.pipeline_manager.service.GraphService.DirectedEdge;
import java.util.List;
import org.junit.jupiter.api.Test;

class EdgeMapperTest {

    private final EdgeMapper edgeMapper = new EdgeMapper();

    @Test
    void toResponse_mapsEdgeFields() {
        EdgeEntity edge = new EdgeEntity(new PipelineEntity("example"), "input", "output");

        EdgeResponse response = edgeMapper.toResponse(edge);

        assertThat(response.sourceNodeId()).isEqualTo("input");
        assertThat(response.targetNodeId()).isEqualTo("output");
    }

    @Test
    void toDirectedEdge_mapsEdgeFields() {
        EdgeEntity edge = new EdgeEntity(new PipelineEntity("example"), "a", "b");

        DirectedEdge directedEdge = edgeMapper.toDirectedEdge(edge);

        assertThat(directedEdge.sourceNodeId()).isEqualTo("a");
        assertThat(directedEdge.targetNodeId()).isEqualTo("b");
    }

    @Test
    void toResponseList_sortsEdges() {
        PipelineEntity pipeline = new PipelineEntity("example");
        List<EdgeEntity> edges = List.of(
                new EdgeEntity(pipeline, "b", "c"),
                new EdgeEntity(pipeline, "a", "b"));

        List<EdgeResponse> responses = edgeMapper.toResponseList(edges);

        assertThat(responses)
                .extracting(EdgeResponse::sourceNodeId)
                .containsExactly("a", "b");
    }
}

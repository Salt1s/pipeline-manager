package com.example.saltis.pipeline_manager.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.saltis.pipeline_manager.dto.EdgeResponse;
import com.example.saltis.pipeline_manager.dto.PipelineResponse;
import com.example.saltis.pipeline_manager.entity.PipelineEntity;
import java.util.List;
import org.junit.jupiter.api.Test;

class PipelineMapperTest {

    private final PipelineMapper pipelineMapper = new PipelineMapper();

    @Test
    void toResponse_mapsPipelineWithNodesAndEdges() {
        PipelineEntity pipeline = new PipelineEntity("example");
        pipeline.setId(42L);
        List<String> nodes = List.of("input", "output");
        List<EdgeResponse> edges = List.of(new EdgeResponse("input", "output"));

        PipelineResponse response = pipelineMapper.toResponse(pipeline, nodes, edges);

        assertThat(response.id()).isEqualTo(42L);
        assertThat(response.name()).isEqualTo("example");
        assertThat(response.nodes()).containsExactly("input", "output");
        assertThat(response.edges()).containsExactly(new EdgeResponse("input", "output"));
    }

    @Test
    void toResponse_returnsMutableCollections() {
        PipelineEntity pipeline = new PipelineEntity("example");
        pipeline.setId(1L);

        PipelineResponse response = pipelineMapper.toResponse(pipeline, List.of("a"), List.of());

        assertThat(response.nodes()).isNotSameAs(List.of("a"));
        assertThat(response.edges()).isNotSameAs(List.of());
    }
}

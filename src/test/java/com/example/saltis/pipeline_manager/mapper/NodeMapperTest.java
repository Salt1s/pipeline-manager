package com.example.saltis.pipeline_manager.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.saltis.pipeline_manager.entity.NodeEntity;
import com.example.saltis.pipeline_manager.entity.PipelineEntity;
import java.util.List;
import org.junit.jupiter.api.Test;

class NodeMapperTest {

    private final NodeMapper nodeMapper = new NodeMapper();

    @Test
    void toNodeId_returnsClientProvidedId() {
        PipelineEntity pipeline = new PipelineEntity("example");
        pipeline.setId(1L);
        NodeEntity node = new NodeEntity(pipeline, "input");

        assertThat(nodeMapper.toNodeId(node)).isEqualTo("input");
    }

    @Test
    void toSortedNodeIds_returnsSortedList() {
        PipelineEntity pipeline = new PipelineEntity("example");
        pipeline.setId(1L);
        List<NodeEntity> nodes = List.of(
                new NodeEntity(pipeline, "output"),
                new NodeEntity(pipeline, "input"),
                new NodeEntity(pipeline, "filter"));

        assertThat(nodeMapper.toSortedNodeIds(nodes))
                .containsExactly("filter", "input", "output");
    }
}

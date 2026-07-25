package com.example.saltis.pipeline_manager.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.saltis.pipeline_manager.dto.PipelineResponse;
import com.example.saltis.pipeline_manager.exception.DuplicateNodeException;
import com.example.saltis.pipeline_manager.exception.EdgeAddException;
import com.example.saltis.pipeline_manager.exception.NodeNotFoundException;
import com.example.saltis.pipeline_manager.exception.PipelineNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class PipelineServiceTest {

    @Autowired
    private PipelineService pipelineService;

    @Test
    void createAndBuildPipelineFromAssignmentExample() {
        PipelineResponse pipeline = pipelineService.createPipeline("example");
        Long pipelineId = pipeline.id();

        pipelineService.addNode(pipelineId, "input");
        pipelineService.addNode(pipelineId, "filter");
        pipelineService.addNode(pipelineId, "enrich");
        pipelineService.addNode(pipelineId, "output");

        pipelineService.addEdge(pipelineId, "input", "filter");
        pipelineService.addEdge(pipelineId, "input", "enrich");
        pipelineService.addEdge(pipelineId, "filter", "output");
        pipelineService.addEdge(pipelineId, "enrich", "output");

        PipelineResponse loaded = pipelineService.getPipeline(pipelineId);
        assertThat(loaded.nodes()).containsExactly("enrich", "filter", "input", "output");
        assertThat(loaded.edges()).hasSize(4);

        var order = pipelineService.getTopologicalOrder(pipelineId);
        assertThat(order).hasSize(4);
        assertThat(order.get(0)).isEqualTo("input");
        assertThat(order.get(3)).isEqualTo("output");
    }

    @Test
    void addEdge_rejectsSelfDependency() {
        Long pipelineId = pipelineService.createPipeline("self-edge").id();
        pipelineService.addNode(pipelineId, "a");

        assertThatThrownBy(() -> pipelineService.addEdge(pipelineId, "a", "a"))
                .isInstanceOf(EdgeAddException.class)
                .hasMessageContaining("Self-dependency");
    }

    @Test
    void addEdge_rejectsMissingNodes() {
        Long pipelineId = pipelineService.createPipeline("missing-node").id();
        pipelineService.addNode(pipelineId, "a");

        assertThatThrownBy(() -> pipelineService.addEdge(pipelineId, "a", "b"))
                .isInstanceOf(NodeNotFoundException.class);
    }

    @Test
    void addEdge_rejectsCycle() {
        Long pipelineId = pipelineService.createPipeline("cycle").id();
        pipelineService.addNode(pipelineId, "a");
        pipelineService.addNode(pipelineId, "b");
        pipelineService.addNode(pipelineId, "c");
        pipelineService.addEdge(pipelineId, "a", "b");
        pipelineService.addEdge(pipelineId, "b", "c");

        assertThatThrownBy(() -> pipelineService.addEdge(pipelineId, "c", "a"))
                .isInstanceOf(EdgeAddException.class)
                .hasMessageContaining("cycle");
    }

    @Test
    void addNode_rejectsDuplicate() {
        Long pipelineId = pipelineService.createPipeline("duplicate").id();
        pipelineService.addNode(pipelineId, "input");

        assertThatThrownBy(() -> pipelineService.addNode(pipelineId, "input"))
                .isInstanceOf(DuplicateNodeException.class);
    }

    @Test
    void getPipeline_throwsWhenNotFound() {
        assertThatThrownBy(() -> pipelineService.getPipeline(999L))
                .isInstanceOf(PipelineNotFoundException.class);
    }
}

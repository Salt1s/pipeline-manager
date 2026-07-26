package com.example.saltis.pipeline_manager.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PipelineControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void fullPipelineFlow_matchesAssignmentExample() throws Exception {
        Long pipelineId = createPipeline("example");

        addNode(pipelineId, "input");
        addNode(pipelineId, "filter");
        addNode(pipelineId, "enrich");
        addNode(pipelineId, "output");

        addEdge(pipelineId, "input", "filter");
        addEdge(pipelineId, "input", "enrich");
        addEdge(pipelineId, "filter", "output");
        addEdge(pipelineId, "enrich", "output");

        mockMvc.perform(get("/pipelines/{id}", pipelineId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(pipelineId))
                .andExpect(jsonPath("$.name").value("example"))
                .andExpect(jsonPath("$.nodes", containsInAnyOrder("input", "filter", "enrich", "output")))
                .andExpect(jsonPath("$.edges", hasSize(4)));

        mockMvc.perform(get("/pipelines/{id}/execution-order", pipelineId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(result -> {
                    String body = result.getResponse().getContentAsString();
                    @SuppressWarnings("unchecked")
                    java.util.List<String> order = JsonPath.read(body, "$");

                    boolean ok = order.equals(java.util.List.of("input", "filter", "enrich", "output"))
                            || order.equals(java.util.List.of("input", "enrich", "filter", "output"));

                    assertThat(ok).isTrue();
                });
    }

    @Test
    void createPipeline_returnsCreatedPipeline() throws Exception {
        mockMvc.perform(post("/pipelines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"new-pipeline"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("new-pipeline"))
                .andExpect(jsonPath("$.nodes", hasSize(0)))
                .andExpect(jsonPath("$.edges", hasSize(0)));
    }

    @Test
    void getPipeline_returnsNotFoundForMissingPipeline() throws Exception {
        mockMvc.perform(get("/pipelines/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Pipeline not found: 999"));
    }

    @Test
    void addNode_returnsConflictForDuplicateNode() throws Exception {
        Long pipelineId = createPipeline("duplicate-node");
        addNode(pipelineId, "input");

        mockMvc.perform(post("/pipelines/{id}/nodes", pipelineId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":"input"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Node already exists: input"));
    }

    @Test
    void addEdge_returnsNotFoundWhenTargetNodeMissing() throws Exception {
        Long pipelineId = createPipeline("missing-target");
        addNode(pipelineId, "a");

        mockMvc.perform(post("/pipelines/{id}/edges", pipelineId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sourceNodeId":"a","targetNodeId":"b"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Node not found: b"));
    }

    @Test
    void addEdge_returnsBadRequestForSelfDependency() throws Exception {
        Long pipelineId = createPipeline("self-edge");
        addNode(pipelineId, "a");

        mockMvc.perform(post("/pipelines/{id}/edges", pipelineId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sourceNodeId":"a","targetNodeId":"a"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Self-dependency not allowed"));
    }

    @Test
    void addEdge_returnsBadRequestWhenEdgeCreatesCycle() throws Exception {
        Long pipelineId = createPipeline("cycle");
        addNode(pipelineId, "a");
        addNode(pipelineId, "b");
        addNode(pipelineId, "c");
        addEdge(pipelineId, "a", "b");
        addEdge(pipelineId, "b", "c");

        mockMvc.perform(post("/pipelines/{id}/edges", pipelineId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sourceNodeId":"c","targetNodeId":"a"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Adding this edge creates a cycle"));
    }

    @Test
    void addEdge_returnsBadRequestForDuplicateEdge() throws Exception {
        Long pipelineId = createPipeline("duplicate-edge");
        addNode(pipelineId, "a");
        addNode(pipelineId, "b");
        addEdge(pipelineId, "a", "b");

        mockMvc.perform(post("/pipelines/{id}/edges", pipelineId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sourceNodeId":"a","targetNodeId":"b"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Edge already exists"));
    }

    @Test
    void executionOrder_respectsDependencies() throws Exception {
        Long pipelineId = createPipeline("order");
        addNode(pipelineId, "a");
        addNode(pipelineId, "b");
        addNode(pipelineId, "c");
        addEdge(pipelineId, "a", "b");
        addEdge(pipelineId, "b", "c");

        MvcResult result = mockMvc.perform(get("/pipelines/{id}/execution-order", pipelineId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", contains("a", "b", "c")))
                .andReturn();

        String body = result.getResponse().getContentAsString();
        List<String> order = JsonPath.read(body, "$");

        assertThat(order).containsExactly("a", "b", "c");
    }

    private Long createPipeline(String name) throws Exception {
        MvcResult result = mockMvc.perform(post("/pipelines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"%s"}
                                """.formatted(name)))
                .andExpect(status().isCreated())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        Number id = JsonPath.read(body, "$.id");
        return id.longValue();
    }

    private void addNode(Long pipelineId, String nodeId) throws Exception {
        mockMvc.perform(post("/pipelines/{id}/nodes", pipelineId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":"%s"}
                                """.formatted(nodeId)))
                .andExpect(status().isCreated());
    }

    private void addEdge(Long pipelineId, String sourceNodeId, String targetNodeId) throws Exception {
        mockMvc.perform(post("/pipelines/{id}/edges", pipelineId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sourceNodeId":"%s","targetNodeId":"%s"}
                                """.formatted(sourceNodeId, targetNodeId)))
                .andExpect(status().isCreated());
    }
}
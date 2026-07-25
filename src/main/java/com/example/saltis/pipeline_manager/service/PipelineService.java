package com.example.saltis.pipeline_manager.service;

import com.example.saltis.pipeline_manager.dto.EdgeResponse;
import com.example.saltis.pipeline_manager.dto.PipelineResponse;
import com.example.saltis.pipeline_manager.entity.EdgeEntity;
import com.example.saltis.pipeline_manager.entity.NodeEntity;
import com.example.saltis.pipeline_manager.entity.PipelineEntity;
import com.example.saltis.pipeline_manager.exception.DuplicateNodeException;
import com.example.saltis.pipeline_manager.exception.EdgeAddException;
import com.example.saltis.pipeline_manager.exception.NodeNotFoundException;
import com.example.saltis.pipeline_manager.exception.PipelineNotFoundException;
import com.example.saltis.pipeline_manager.repository.EdgeRepository;
import com.example.saltis.pipeline_manager.repository.NodeRepository;
import com.example.saltis.pipeline_manager.repository.PipelineRepository;
import com.example.saltis.pipeline_manager.service.GraphService.DirectedEdge;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PipelineService {

    private final PipelineRepository pipelineRepository;
    private final NodeRepository nodeRepository;
    private final EdgeRepository edgeRepository;
    private final GraphService graphService;

    @Transactional
    public PipelineResponse createPipeline(String name) {
        PipelineEntity pipeline = pipelineRepository.save(new PipelineEntity(name));
        return toResponse(pipeline, List.of(), List.of());
    }

    @Transactional
    public PipelineResponse addNode(Long pipelineId, String nodeId) {
        PipelineEntity pipeline = findPipelineOrThrow(pipelineId);
        if (nodeRepository.existsByIdPipelineIdAndIdNodeId(pipelineId, nodeId)) {
            throw new DuplicateNodeException(nodeId);
        }
        nodeRepository.save(new NodeEntity(pipeline, nodeId));
        return loadPipelineResponse(pipelineId);
    }

    @Transactional
    public PipelineResponse addEdge(Long pipelineId, String sourceNodeId, String targetNodeId) {
        PipelineEntity pipeline = findPipelineOrThrow(pipelineId);
        ensureNodeExists(pipelineId, sourceNodeId);
        ensureNodeExists(pipelineId, targetNodeId);

        if (sourceNodeId.equals(targetNodeId)) {
            throw new EdgeAddException("Self-dependency not allowed");
        }
        if (edgeRepository.existsByPipelineIdAndSourceNodeIdAndTargetNodeId(
                pipelineId, sourceNodeId, targetNodeId)) {
            throw new EdgeAddException("Edge already exists");
        }

        List<DirectedEdge> edges = new ArrayList<>(loadEdges(pipelineId));
        edges.add(new DirectedEdge(sourceNodeId, targetNodeId));
        List<String> nodeIds = loadNodeIds(pipelineId);
        if (graphService.hasCycle(nodeIds, edges)) {
            throw new EdgeAddException("Adding this edge creates a cycle");
        }

        edgeRepository.save(new EdgeEntity(pipeline, sourceNodeId, targetNodeId));
        return loadPipelineResponse(pipelineId);
    }

    @Transactional(readOnly = true)
    public PipelineResponse getPipeline(Long pipelineId) {
        findPipelineOrThrow(pipelineId);
        return loadPipelineResponse(pipelineId);
    }

    @Transactional(readOnly = true)
    public List<String> getTopologicalOrder(Long pipelineId) {
        findPipelineOrThrow(pipelineId);
        List<String> nodeIds = loadNodeIds(pipelineId);
        List<DirectedEdge> edges = loadEdges(pipelineId);
        List<String> order = graphService.topologicalSort(nodeIds, edges);
        if (order.size() != nodeIds.size()) {
            throw new IllegalStateException("Pipeline contains a cycle");
        }
        return order;
    }

    private PipelineEntity findPipelineOrThrow(Long pipelineId) {
        return pipelineRepository.findById(pipelineId)
                .orElseThrow(() -> new PipelineNotFoundException(pipelineId));
    }

    private void ensureNodeExists(Long pipelineId, String nodeId) {
        if (!nodeRepository.existsByIdPipelineIdAndIdNodeId(pipelineId, nodeId)) {
            throw new NodeNotFoundException(nodeId);
        }
    }

    private PipelineResponse loadPipelineResponse(Long pipelineId) {
        PipelineEntity pipeline = findPipelineOrThrow(pipelineId);
        List<String> nodeIds = loadNodeIds(pipelineId);
        List<EdgeResponse> edges = loadEdgeResponses(pipelineId);
        return toResponse(pipeline, nodeIds, edges);
    }

    private List<String> loadNodeIds(Long pipelineId) {
        return nodeRepository.findByIdPipelineId(pipelineId).stream()
                .map(node -> node.getId().getNodeId())
                .sorted()
                .toList();
    }

    private List<DirectedEdge> loadEdges(Long pipelineId) {
        return edgeRepository.findByPipelineId(pipelineId).stream()
                .map(edge -> new DirectedEdge(edge.getSourceNodeId(), edge.getTargetNodeId()))
                .toList();
    }

    private List<EdgeResponse> loadEdgeResponses(Long pipelineId) {
        return edgeRepository.findByPipelineId(pipelineId).stream()
                .sorted(Comparator
                        .comparing(EdgeEntity::getSourceNodeId)
                        .thenComparing(EdgeEntity::getTargetNodeId))
                .map(edge -> new EdgeResponse(edge.getSourceNodeId(), edge.getTargetNodeId()))
                .toList();
    }

    private PipelineResponse toResponse(
            PipelineEntity pipeline, List<String> nodeIds, List<EdgeResponse> edges) {
        return new PipelineResponse(
                pipeline.getId(),
                pipeline.getName(),
                new ArrayList<>(nodeIds),
                new ArrayList<>(edges));
    }
}

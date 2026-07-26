package com.example.saltis.pipeline_manager.mapper;

import com.example.saltis.pipeline_manager.dto.EdgeResponse;
import com.example.saltis.pipeline_manager.entity.EdgeEntity;
import com.example.saltis.pipeline_manager.service.GraphService.DirectedEdge;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class EdgeMapper {

    public EdgeResponse toResponse(EdgeEntity edge) {
        return new EdgeResponse(edge.getSourceNodeId(), edge.getTargetNodeId());
    }

    public DirectedEdge toDirectedEdge(EdgeEntity edge) {
        return new DirectedEdge(edge.getSourceNodeId(), edge.getTargetNodeId());
    }

    public List<EdgeResponse> toResponseList(List<EdgeEntity> edges) {
        return edges.stream()
                .sorted(Comparator
                        .comparing(EdgeEntity::getSourceNodeId)
                        .thenComparing(EdgeEntity::getTargetNodeId))
                .map(this::toResponse)
                .toList();
    }

    public List<DirectedEdge> toDirectedEdgeList(List<EdgeEntity> edges) {
        return edges.stream()
                .map(this::toDirectedEdge)
                .toList();
    }
}

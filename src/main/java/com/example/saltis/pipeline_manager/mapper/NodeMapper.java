package com.example.saltis.pipeline_manager.mapper;

import com.example.saltis.pipeline_manager.entity.NodeEntity;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class NodeMapper {

    public String toNodeId(NodeEntity node) {
        return node.getId().getNodeId();
    }

    public List<String> toSortedNodeIds(List<NodeEntity> nodes) {
        return nodes.stream()
                .map(this::toNodeId)
                .sorted()
                .toList();
    }
}

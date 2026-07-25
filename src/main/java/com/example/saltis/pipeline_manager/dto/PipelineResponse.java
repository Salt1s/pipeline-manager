package com.example.saltis.pipeline_manager.dto;

import java.util.List;

public record PipelineResponse(
        Long id,
        String name,
        List<String> nodes,
        List<EdgeResponse> edges
) {
}

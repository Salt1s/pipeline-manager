package com.example.saltis.pipeline_manager.mapper;

import com.example.saltis.pipeline_manager.dto.EdgeResponse;
import com.example.saltis.pipeline_manager.dto.PipelineResponse;
import com.example.saltis.pipeline_manager.entity.PipelineEntity;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PipelineMapper {

    public PipelineResponse toResponse(
            PipelineEntity pipeline, List<String> nodeIds, List<EdgeResponse> edges) {
        return new PipelineResponse(
                pipeline.getId(),
                pipeline.getName(),
                new ArrayList<>(nodeIds),
                new ArrayList<>(edges));
    }
}

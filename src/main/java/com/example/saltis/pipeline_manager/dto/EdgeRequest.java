package com.example.saltis.pipeline_manager.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EdgeRequest {
    private String sourceNodeId;
    private String targetNodeId;
}

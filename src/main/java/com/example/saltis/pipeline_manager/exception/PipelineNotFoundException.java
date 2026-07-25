package com.example.saltis.pipeline_manager.exception;

public class PipelineNotFoundException extends RuntimeException {

    public PipelineNotFoundException(Long pipelineId) {
        super("Pipeline not found: " + pipelineId);
    }
}

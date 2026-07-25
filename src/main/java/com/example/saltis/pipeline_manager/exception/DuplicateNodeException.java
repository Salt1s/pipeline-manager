package com.example.saltis.pipeline_manager.exception;

public class DuplicateNodeException extends RuntimeException {

    public DuplicateNodeException(String nodeId) {
        super("Node already exists: " + nodeId);
    }
}

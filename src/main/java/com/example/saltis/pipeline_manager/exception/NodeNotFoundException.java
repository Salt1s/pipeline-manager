package com.example.saltis.pipeline_manager.exception;

public class NodeNotFoundException extends RuntimeException {

    public NodeNotFoundException(String nodeId) {
        super("Node not found: " + nodeId);
    }
}

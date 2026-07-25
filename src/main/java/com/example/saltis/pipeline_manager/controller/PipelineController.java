package com.example.saltis.pipeline_manager.controller;

import com.example.saltis.pipeline_manager.dto.CreatePipelineRequest;
import com.example.saltis.pipeline_manager.dto.EdgeRequest;
import com.example.saltis.pipeline_manager.dto.NodeRequest;
import com.example.saltis.pipeline_manager.dto.PipelineResponse;
import com.example.saltis.pipeline_manager.service.PipelineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/pipelines")
@Tag(name = "Pipelines", description = "Создание пайплайнов, узлов, зависимостей и получение порядка выполнения")
public class PipelineController {

    private final PipelineService service;

    @PostMapping
    @Operation(summary = "Создать пайплайн")
    public ResponseEntity<PipelineResponse> createPipeline(@RequestBody CreatePipelineRequest request) {
        PipelineResponse pipeline = service.createPipeline(request.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(pipeline);
    }

    @PostMapping("/{pipelineId}/nodes")
    @Operation(summary = "Добавить узел в пайплайн")
    public ResponseEntity<PipelineResponse> addNode(@PathVariable Long pipelineId,
                                                    @RequestBody NodeRequest node) {
        PipelineResponse pipeline = service.addNode(pipelineId, node.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(pipeline);
    }

    @PostMapping("/{pipelineId}/edges")
    @Operation(summary = "Добавить зависимость между узлами")
    public ResponseEntity<PipelineResponse> addEdge(@PathVariable Long pipelineId,
                                                    @RequestBody EdgeRequest edge) {
        PipelineResponse pipeline = service.addEdge(
                pipelineId, edge.getSourceNodeId(), edge.getTargetNodeId());
        return ResponseEntity.status(HttpStatus.CREATED).body(pipeline);
    }

    @GetMapping("/{pipelineId}")
    @Operation(summary = "Получить пайплайн целиком")
    public ResponseEntity<PipelineResponse> getPipeline(@PathVariable Long pipelineId) {
        return ResponseEntity.ok(service.getPipeline(pipelineId));
    }

    @GetMapping("/{pipelineId}/execution-order")
    @Operation(summary = "Получить топологический порядок узлов")
    public ResponseEntity<List<String>> getExecutionOrder(@PathVariable Long pipelineId) {
        return ResponseEntity.ok(service.getTopologicalOrder(pipelineId));
    }
}

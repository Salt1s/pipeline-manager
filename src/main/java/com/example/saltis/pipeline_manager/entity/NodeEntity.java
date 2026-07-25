package com.example.saltis.pipeline_manager.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "nodes")
@Getter
@Setter
@NoArgsConstructor
public class NodeEntity {

    @EmbeddedId
    private NodeId id;

    @MapsId("pipelineId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pipeline_id")
    private PipelineEntity pipeline;

    public NodeEntity(PipelineEntity pipeline, String nodeId) {
        this.pipeline = pipeline;
        this.id = new NodeId(pipeline.getId(), nodeId);
    }
}

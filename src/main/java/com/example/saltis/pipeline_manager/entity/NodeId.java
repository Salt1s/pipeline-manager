package com.example.saltis.pipeline_manager.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class NodeId implements Serializable {

    @Column(name = "pipeline_id")
    private Long pipelineId;

    @Column(name = "node_id")
    private String nodeId;
}

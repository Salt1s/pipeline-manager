package com.example.saltis.pipeline_manager.repository;

import com.example.saltis.pipeline_manager.entity.NodeEntity;
import com.example.saltis.pipeline_manager.entity.NodeId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NodeRepository extends JpaRepository<NodeEntity, NodeId> {

    List<NodeEntity> findByIdPipelineId(Long pipelineId);

    boolean existsByIdPipelineIdAndIdNodeId(Long pipelineId, String nodeId);
}

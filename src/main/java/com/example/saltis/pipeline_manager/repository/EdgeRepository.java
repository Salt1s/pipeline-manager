package com.example.saltis.pipeline_manager.repository;

import com.example.saltis.pipeline_manager.entity.EdgeEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EdgeRepository extends JpaRepository<EdgeEntity, Long> {

    List<EdgeEntity> findByPipelineId(Long pipelineId);

    boolean existsByPipelineIdAndSourceNodeIdAndTargetNodeId(
            Long pipelineId, String sourceNodeId, String targetNodeId);
}

package com.example.saltis.pipeline_manager.repository;

import com.example.saltis.pipeline_manager.entity.PipelineEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PipelineRepository extends JpaRepository<PipelineEntity, Long> {
}

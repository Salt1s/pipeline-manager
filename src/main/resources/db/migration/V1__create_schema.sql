CREATE TABLE pipelines
(
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE nodes
(
    pipeline_id BIGINT       NOT NULL,
    node_id     VARCHAR(255) NOT NULL,
    PRIMARY KEY (pipeline_id, node_id),
    CONSTRAINT fk_nodes_pipeline
        FOREIGN KEY (pipeline_id) REFERENCES pipelines (id) ON DELETE CASCADE
);

CREATE TABLE edges
(
    id             BIGSERIAL PRIMARY KEY,
    pipeline_id    BIGINT       NOT NULL,
    source_node_id VARCHAR(255) NOT NULL,
    target_node_id VARCHAR(255) NOT NULL,
    CONSTRAINT uk_edges_pipeline_source_target
        UNIQUE (pipeline_id, source_node_id, target_node_id),
    CONSTRAINT fk_edges_pipeline
        FOREIGN KEY (pipeline_id) REFERENCES pipelines (id) ON DELETE CASCADE
);

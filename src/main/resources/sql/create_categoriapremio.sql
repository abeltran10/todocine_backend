CREATE TABLE categoriapremio (
                                        categoria BIGINT NOT NULL,
                                        premio    BIGINT NOT NULL,

                                        CONSTRAINT pk_categoriapremio
                                            PRIMARY KEY (categoria, premio),

                                        CONSTRAINT fk_categoriapremio_categoria
                                            FOREIGN KEY (categoria) REFERENCES categoria (id)
                                                ON DELETE CASCADE,

                                        CONSTRAINT fk_categoriapremio_premio
                                            FOREIGN KEY (premio) REFERENCES premio (id)
                                                ON DELETE CASCADE
);

CREATE INDEX idx_categoriapremio_premio
    ON categoriapremio (premio);
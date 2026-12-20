CREATE TABLE ganador (
                         anyo      INTEGER NOT NULL,
                         movie     BIGINT  NOT NULL,
                         categoria BIGINT  NOT NULL,
                         premio    BIGINT  NOT NULL,

                         CONSTRAINT ganador_pkey
                             PRIMARY KEY (anyo, categoria, premio, movie),

                         CONSTRAINT fk_ganador_categoriapremio
                             FOREIGN KEY (categoria, premio) REFERENCES categoriapremio (categoria, premio)
                                 ON DELETE RESTRICT,

                         CONSTRAINT fk_ganador_movie
                             FOREIGN KEY (movie) REFERENCES movie (id)
                                 ON DELETE RESTRICT
);

CREATE INDEX idx_ganador_categoria_premio_anyo
    ON ganador (premio, anyo ASC, categoria);
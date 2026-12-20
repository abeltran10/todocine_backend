CREATE TABLE valoracionlista (
                                 lista      BIGINT           NOT NULL,
                                 usuario    VARCHAR(255)     NOT NULL,
                                 puntuacion DOUBLE PRECISION,
                                 comentario VARCHAR(255),
                                 fecha      TIMESTAMP(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                 CONSTRAINT valoracionlista_pkey
                                     PRIMARY KEY (lista, usuario),

                                 CONSTRAINT fk_valoracionlista_lista
                                     FOREIGN KEY (lista) REFERENCES lista (id)
                                         ON DELETE CASCADE,

                                 CONSTRAINT fk_valoracionlista_usuario
                                     FOREIGN KEY (usuario) REFERENCES usuario (username)
                                         ON DELETE CASCADE,

                                 CONSTRAINT chk_valoracionlista_puntuacion_range
                                     CHECK (puntuacion IS NULL OR (puntuacion >= 0 AND puntuacion <= 5)),

                                 CONSTRAINT chk_valoracionlista_contenido_presente
                                     CHECK (puntuacion IS NOT NULL OR BTRIM(comentario) <> '')
);

CREATE INDEX idx_valoracionlista_usuario_fecha
    ON valoracionlista (usuario, fecha DESC);

CREATE INDEX idx_valoracionlista_lista_fecha
    ON valoracionlista (lista, fecha DESC);
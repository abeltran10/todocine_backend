CREATE TABLE votocomentario (
                                comentario BIGINT       NOT NULL,
                                usuario    VARCHAR(255) NOT NULL,
                                tipo       VARCHAR(16)  NOT NULL,

                                CONSTRAINT votocomentario_pkey
                                    PRIMARY KEY (comentario, usuario),

                                CONSTRAINT fk_votocomentario_comentario
                                    FOREIGN KEY (comentario) REFERENCES comentario (id)
                                        ON DELETE CASCADE,

                                CONSTRAINT fk_votocomentario_usuario
                                    FOREIGN KEY (usuario) REFERENCES usuario (username)
                                        ON DELETE CASCADE,

                                CONSTRAINT chk_votocomentario_tipo
                                    CHECK (tipo IN ('LIKE', 'DISLIKE'))
);

CREATE INDEX idx_votocomentario_usuario_tipo
    ON votocomentario (usuario, tipo);

CREATE INDEX idx_votocomentario_comentario_tipo
    ON votocomentario (comentario, tipo);
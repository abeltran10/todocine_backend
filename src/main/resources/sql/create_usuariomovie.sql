CREATE TABLE usuariomovie (
                              usuario   VARCHAR(255)     NOT NULL,
                              movie     BIGINT           NOT NULL,
                              favoritos VARCHAR(1) DEFAULT 'N',
                              vista     VARCHAR(1) DEFAULT 'N',
                              voto      DOUBLE PRECISION,

                              CONSTRAINT usuariomovie_pkey
                                  PRIMARY KEY (movie, usuario),

                              CONSTRAINT fk_usuariomovie_usuario
                                  FOREIGN KEY (usuario) REFERENCES usuario (username)
                                      ON DELETE CASCADE,

                              CONSTRAINT fk_usuariomovie_movie
                                  FOREIGN KEY (movie) REFERENCES movie (id)
                                      ON DELETE CASCADE,

                              CONSTRAINT chk_usuariomovie_voto_range
                                  CHECK (voto IS NULL OR (voto >= 0 AND voto <= 5))
);

CREATE INDEX idx_usuariomovie_usuario_favoritos
    ON usuariomovie (usuario, movie)
    WHERE favoritos = TRUE;

CREATE INDEX idx_usuariomovie_usuario_vista
    ON usuariomovie (usuario, movie)
    WHERE vista = TRUE;

CREATE INDEX idx_usuariomovie_usuario_voto
    ON usuariomovie (usuario, movie)
    WHERE voto IS NOT NULL;
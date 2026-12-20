CREATE TABLE usuarioseguidores (
                                   usuario  VARCHAR(255) NOT NULL,
                                   seguidor VARCHAR(255) NOT NULL,

                                   CONSTRAINT usuarioseguidores_pkey
                                       PRIMARY KEY (usuario, seguidor),

                                   CONSTRAINT fk_usuarioseguidores_usuario
                                       FOREIGN KEY (usuario) REFERENCES usuario (username)
                                           ON DELETE CASCADE,

                                   CONSTRAINT fk_usuarioseguidores_seguidor
                                       FOREIGN KEY (seguidor) REFERENCES usuario (username)
                                           ON DELETE CASCADE,

                                   CONSTRAINT chk_usuarioseguidores_no_autofollow
                                       CHECK (usuario <> seguidor)
);

CREATE INDEX idx_usuarioseguidores_seguidor
    ON usuarioseguidores (seguidor);
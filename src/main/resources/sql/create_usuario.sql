CREATE TABLE usuario (
                         username              VARCHAR(255) NOT NULL,
                         password              VARCHAR(255) NOT NULL,
                         rol                   VARCHAR(50)  NOT NULL DEFAULT 'USUARIO',
                         enabled               BOOLEAN      NOT NULL DEFAULT TRUE,
                         account_non_expired   BOOLEAN      NOT NULL DEFAULT TRUE,
                         account_non_locked    BOOLEAN      NOT NULL DEFAULT TRUE,
                         credentials_non_expired BOOLEAN      NOT NULL DEFAULT TRUE,

                         CONSTRAINT usuario_pkey
                             PRIMARY KEY (username),

                         CONSTRAINT chk_usuario_username_no_vacio
                             CHECK (BTRIM(username) <> ''),

                         CONSTRAINT chk_usuario_rol_valido
                             CHECK (rol IN ('USUARIO', 'ADMIN'))
);
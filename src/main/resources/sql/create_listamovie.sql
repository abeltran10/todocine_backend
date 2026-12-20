CREATE TABLE listamovies (
                             lista BIGINT NOT NULL,
                             movie BIGINT NOT NULL,

                             CONSTRAINT listamovies_pkey
                                 PRIMARY KEY (lista, movie),

                             CONSTRAINT fk_listamovies_lista
                                 FOREIGN KEY (lista) REFERENCES lista (id)
                                     ON DELETE CASCADE,

                             CONSTRAINT fk_listamovies_movie
                                 FOREIGN KEY (movie) REFERENCES movie (id)
                                     ON DELETE CASCADE
);

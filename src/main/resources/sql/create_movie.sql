CREATE TABLE movie (
                       id                BIGINT           NOT NULL,
                       title             VARCHAR(255)     NOT NULL,
                       original_title    VARCHAR(255),
                       original_language VARCHAR(16),
                       release_date      DATE,
                       overview          VARCHAR(980),
                       poster_path       VARCHAR(255),
                       popularity        DOUBLE PRECISION NOT NULL DEFAULT 0,
                       vote_average      DOUBLE PRECISION NOT NULL DEFAULT 0,
                       vote_count        INTEGER          NOT NULL DEFAULT 0,
                       votos_mediatc     DOUBLE PRECISION NOT NULL DEFAULT 0,
                       total_votostc     INTEGER          NOT NULL DEFAULT 0,

                       CONSTRAINT movie_pkey
                           PRIMARY KEY (id),

                       CONSTRAINT chk_movie_popularity_non_neg
                           CHECK (popularity >= 0),

                       CONSTRAINT chk_movie_vote_average_range
                           CHECK (vote_average >= 0 AND vote_average <= 10),

                       CONSTRAINT chk_movie_vote_count_non_neg
                           CHECK (vote_count >= 0),

                       CONSTRAINT chk_movie_votos_mediatc_range
                           CHECK (votos_mediatc >= 0 AND votos_mediatc <= 10),

                       CONSTRAINT chk_movie_total_votostc_non_neg
                           CHECK (total_votostc >= 0)
);

CREATE INDEX idx_movie_release_date
    ON movie (release_date DESC NULLS LAST);

CREATE INDEX idx_movie_title
    ON movie (title);
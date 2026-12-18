package com.todocine.dao;

import com.todocine.entities.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MovieDAO extends JpaRepository<Movie, Long> {

    @Modifying
    @Query(value = """
        INSERT INTO movie (
            id,
            original_title,
            title,
            poster_path,
            overview,
            release_date,
            popularity,
            vote_count,
            vote_average,
            original_language
        )
        VALUES (
            :#{#movie.id},
            :#{#movie.originalTitle},
            :#{#movie.title},
            :#{#movie.posterPath},
            :#{#movie.overview},
            :#{#movie.releaseDate},
            :#{#movie.popularity},
            :#{#movie.voteCount},
            :#{#movie.voteAverage},
            :#{#movie.originalLanguage}
        )
        ON CONFLICT (id) DO NOTHING
        """, nativeQuery = true)
    int insertIfAbsent(@Param("movie") Movie movie);


    @Modifying(clearAutomatically = true)
    @Query(value = """
    UPDATE movie m
    SET total_votostc = agg.total_votos,
        votos_mediatc = ROUND(agg.media_votos::numeric, 2)::double precision
    FROM (
        SELECT COUNT(um.voto) AS total_votos,
               COALESCE(AVG(um.voto), 0.0) AS media_votos
        FROM usuariomovie um
        WHERE um.movie = :movieId
          AND um.voto IS NOT NULL
          AND um.voto > 0
    ) agg
    WHERE m.id = :movieId
    """, nativeQuery = true)
    int recalcularEstadisticasAtomico(@Param("movieId") Long movieId);
}

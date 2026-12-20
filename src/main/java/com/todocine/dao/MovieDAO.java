package com.todocine.dao;

import com.todocine.entities.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MovieDAO extends JpaRepository<Movie, Long>, MovieRepo {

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

}

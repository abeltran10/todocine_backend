package com.todocine.service.impl;


import com.abeltran.exceptions.BadGatewayException;
import com.abeltran.exceptions.BadRequestException;
import com.abeltran.exceptions.NotFoundException;
import com.abeltran.service.impl.BaseServiceImpl;
import com.todocine.dao.ComentarioDAO;
import com.todocine.dao.MovieDAO;
import com.todocine.dao.UsuarioMovieDAO;
import com.todocine.dto.response.MovieDTO;
import com.todocine.dto.response.MovieDetailDTO;
import com.todocine.dto.response.Paginator;
import com.todocine.entities.Movie;
import com.todocine.entities.UserMovieId;
import com.todocine.entities.Usuario;
import com.todocine.entities.UsuarioMovie;
import com.todocine.service.MovieService;
import com.todocine.service.TMDBService;
import com.todocine.utils.mapper.MovieMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.Map;

import static com.todocine.utils.Constants.*;

@Service
public class MovieServiceImpl extends BaseServiceImpl implements MovieService {

    Logger logger = LoggerFactory.getLogger(MovieServiceImpl.class);

    @Autowired
    private TMDBService tmdbService;

    @Autowired
    private MovieDAO movieDAO;

    @Autowired
    private UsuarioMovieDAO usuarioMovieDAO;

    @Autowired
    private ComentarioDAO comentarioDAO;

    @Override
    @Transactional
    public MovieDetailDTO getMovieDetailById(Long id) {
        Boolean favorito = false;
        Boolean vista = false;
        Double voto = null;

        try {
            MovieDTO movieDTO = tmdbService.getMovieById(id);

            if (movieDTO != null) {
                Movie movie = movieDAO.findById(id).orElse(null);

                if (movie != null) {
                    movieDTO.setVotosMediaTC(movie.getVotosMediaTC());
                    movieDTO.setTotalVotosTC(movie.getTotalVotosTC());
                } else {
                    movie = MovieMapper.toEntity(movieDTO);
                }

                UserMovieId userMovieId = new UserMovieId(new Usuario(getCurrentUsername()), movie);

                UsuarioMovie usuarioMovie = usuarioMovieDAO.findById(userMovieId).orElse(null);

                if (usuarioMovie != null) {
                    favorito = usuarioMovie.getFavoritos();
                    vista = usuarioMovie.getVista();
                    voto = usuarioMovie.getVoto();
                }

                return new MovieDetailDTO(movieDTO, favorito, voto, vista);

            } else {
                throw new NotFoundException(MOVIE_NOTFOUND);
            }
        } catch (IOException ex) {
            throw new BadGatewayException(TMDB_ERROR);
        }
    }

    @Override
    public Paginator<MovieDTO> getMovies(Map<String, String> filters, Integer pagina) {
        Paginator<MovieDTO> moviePage = new Paginator<>();
        try {

            if (!filters.get(MOVIE_NAME).isBlank()) {
                moviePage = tmdbService.getMoviesByName(filters.get(MOVIE_NAME), pagina);
            } else if (!filters.get(MOVIE_STATUS).isBlank() && !filters.get(MOVIE_REGION).isBlank()) {
                moviePage = tmdbService.getMoviesPlayingNow(filters.get(MOVIE_REGION), pagina);
            } else {
                throw new BadRequestException(MOVIE_SEARCH_BADREQUEST);
            }

            return moviePage;

        } catch (IOException e) {
            throw new BadGatewayException(TMDB_ERROR);
        }
    }

}


package com.todocine.utils.mapper;

import com.todocine.dto.request.UsuarioMovieDTO;
import com.todocine.entities.Movie;
import com.todocine.entities.UserMovieId;
import com.todocine.entities.Usuario;
import com.todocine.entities.UsuarioMovie;

public class UsuarioMovieMapper {

    public static UsuarioMovie toEntity(UsuarioMovieDTO usuarioMovieDTO, String username) {
        Usuario usuario = new Usuario(username);
        Movie movie = new Movie(usuarioMovieDTO.getMovieId());

        UsuarioMovie usuarioMovie = new UsuarioMovie(new UserMovieId(usuario, movie));
        usuarioMovie.setFavoritos(usuarioMovieDTO.getFavoritos());
        usuarioMovie.setVista(usuarioMovieDTO.getVista());
        usuarioMovie.setVoto(usuarioMovieDTO.getVoto());

        return usuarioMovie;
    }

}

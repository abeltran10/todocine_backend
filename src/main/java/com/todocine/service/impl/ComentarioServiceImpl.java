package com.todocine.service.impl;

import com.abeltran.service.impl.BaseServiceImpl;
import com.todocine.dao.ComentarioDAO;
import com.todocine.dao.MovieDAO;
import com.todocine.dto.VotoComentarioDTO;
import com.todocine.dto.request.ComentarioReqDTO;
import com.todocine.dto.response.ComentarioDTO;
import com.todocine.dto.response.MovieDTO;
import com.todocine.entities.*;
import com.todocine.enums.TipoActividad;
import com.todocine.enums.TipoVoto;
import com.abeltran.exceptions.*;
import com.todocine.service.ActividadService;
import com.todocine.service.ComentarioService;
import com.todocine.service.TMDBService;
import com.todocine.utils.Constants;
import com.todocine.utils.mapper.ComentarioMapper;
import com.todocine.utils.mapper.MovieMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import static com.todocine.utils.Constants.*;

@Service
public class ComentarioServiceImpl extends BaseServiceImpl implements ComentarioService {

    @Autowired
    private ComentarioDAO comentarioDAO;

    @Autowired
    private TMDBService tmdbService;

    @Autowired
    private MovieDAO movieDAO;

    @Autowired
    private ActividadService actividadService;


    @Override
    @Transactional(readOnly = true)
    public List<ComentarioDTO> getComentariosByMovie(Long id) {
        Movie movie = getMovie(id);

        if (movie == null) {
            throw new NotFoundException(MOVIE_NOTFOUND);
        }

        return comentarioDAO.findByMovieIdAndParentIsNullOrderByFechaCreacionDesc(movie.getId())
                .stream().map(ComentarioMapper::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComentarioDTO> getComentarioReplies(Long id) {
        Comentario comentario = comentarioDAO.findById(id).orElseThrow(() -> new NotFoundException(COMMENT_NOTEXISTS));

        return comentarioDAO.findByParentIdOrderByFechaCreacionDesc(comentario.getId()).stream()
                .map(ComentarioMapper::toDTO).toList();
    }

    @Override
    @Transactional
    public ComentarioDTO guardarComentario(Long movieId, ComentarioReqDTO comentarioReqDTO) {
        ComentarioDTO comentarioDTO = null;

        if (!movieId.equals(comentarioReqDTO.getMovieId())) {
            throw new BadRequestException(ID_NOT_MATCH);
        }

        if (!getCurrentUsername().equals(comentarioReqDTO.getUsername())) {
            throw new ForbiddenException(Constants.USER_FORBIDDEN);
        }

        if (comentarioReqDTO.getId() == null) {
            comentarioDTO = insertarComentario(comentarioReqDTO);
        } else {
            comentarioDTO = updateComentario(comentarioReqDTO);
        }

        return comentarioDTO;
    }


    private ComentarioDTO insertarComentario(ComentarioReqDTO comentarioReqDTO) {
        Movie movie = movieDAO.findById(comentarioReqDTO.getMovieId()).orElse(null);

        if (movie == null) {
            try {
                MovieDTO movieDTO = tmdbService.getMovieById(comentarioReqDTO.getMovieId());

                if (movieDTO == null) {
                    throw new NotFoundException(Constants.MOVIE_NOTFOUND);
                }

                movie = movieDAO.save(MovieMapper.toEntity(movieDTO));
            } catch (IOException ex) {
                throw new BadGatewayException(Constants.TMDB_ERROR);
            }
        }

        Comentario parent = null;

        if (comentarioReqDTO.getParentId() != null) {
            parent = comentarioDAO.findById(comentarioReqDTO.getParentId())
                    .orElseThrow(() -> new NotFoundException(PARENT_COMMENT_NOTEXISTS));

            if (!parent.getMovie().getId().equals(comentarioReqDTO.getMovieId())) {
                throw new BadRequestException(COMMENT_WRONG_THREAD);
            }

        }

        if ((comentarioReqDTO.getParentId() == null
                && comentarioDAO.existsByUsuario_UsernameAndMovie_IdAndParentIsNull(
                getCurrentUsername(), movie.getId())) || (comentarioReqDTO.getParentId() != null &&
                comentarioDAO.existsByUsuario_UsernameAndMovie_IdAndParent_Id(getCurrentUsername(),
                        movie.getId(), comentarioReqDTO.getParentId()))) {
            throw new ConflictException(ALREADY_ADDED_COMMENT);
        }

        Comentario comentario = new Comentario();
        comentario.setMovie(movie);
        comentario.setUsuario(new Usuario(getCurrentUsername()));
        comentario.setContenido(comentarioReqDTO.getContenido());
        comentario.setParent(parent);
        comentario.setFechaCreacion(LocalDateTime.now());

        comentarioDAO.save(comentario);

        actividadService.guardarActividad(new Usuario(getCurrentUsername()), TipoActividad.POST_COMENTARIO,
                comentario.getId(), movie.getTitle(),
                movie.getPosterPath(), "Comentario en la película " + movie.getId().toString());

        return ComentarioMapper.toDTO(comentario);

    }

    private ComentarioDTO updateComentario(ComentarioReqDTO comentarioReqDTO) {
        Comentario comentario = comentarioDAO.findById(comentarioReqDTO.getId()).orElseThrow(() -> new NotFoundException(COMMENT_NOTEXISTS));

        if (!getCurrentUsername().equals(comentario.getUsuario().getUsername()))
            throw new ForbiddenException(Constants.USER_FORBIDDEN);

        if (!comentario.getMovie().getId().equals(comentarioReqDTO.getMovieId()))
            throw new BadRequestException(COMMENT_WRONG_MOVIE);

        comentario.setContenido(comentarioReqDTO.getContenido());

        actividadService.guardarActividad(new Usuario(getCurrentUsername()), TipoActividad.UPDATE_COMENTARIO,
                comentario.getId(), comentario.getMovie().getTitle(),
                comentario.getMovie().getPosterPath(),
                "Modificado el comentario para la película " + comentario.getMovie().getId().toString());

        return ComentarioMapper.toDTO(comentarioDAO.save(comentario));

    }

    @Override
    @Transactional
    public ComentarioDTO votarComentario(Long id, VotoComentarioDTO votoComentarioDTO) {
        if (!id.equals(votoComentarioDTO.getComentarioId())) {
            throw new BadRequestException(ID_NOT_MATCH);
        }

        if (!getCurrentUsername().equals(votoComentarioDTO.getUsername())) {
            throw new ForbiddenException(Constants.USER_FORBIDDEN);
        }

        Comentario comentario = comentarioDAO.findById(votoComentarioDTO.getComentarioId())
                .orElseThrow(() -> new NotFoundException(COMMENT_NOTEXISTS));

        TipoVoto nuevoTipo = TipoVoto.LIKE.getValue() == votoComentarioDTO.getVoto()
                ? TipoVoto.LIKE
                : TipoVoto.DISLIKE;

        VotoComentario votoExistente = comentario.getVotes().stream()
                .filter(v -> v.getId().getUsuario() != null && getCurrentUsername().equals(v.getId().getUsuario().getUsername()))
                .findFirst()
                .orElse(null);

        if (votoExistente != null) {
            votoExistente.setTipo(nuevoTipo);
        } else {
            VotoComentarioId votoComentarioId = new VotoComentarioId(comentario, new Usuario(getCurrentUsername()));
            VotoComentario nuevoVoto = new VotoComentario(votoComentarioId);
            nuevoVoto.setTipo(nuevoTipo);
            comentario.getVotes().add(nuevoVoto);
        }

        comentarioDAO.save(comentario);

        actividadService.guardarActividad(new Usuario(getCurrentUsername()), TipoActividad.VOTAR_COMENTARIO,
                comentario.getId(), comentario.getMovie().getTitle(),
                comentario.getMovie().getPosterPath(), "Voto para el comentario " + nuevoTipo.getName());

        return ComentarioMapper.toDTO(comentario);
    }

    @Override
    @Transactional
    public void deleteComenatario(Long comentarioId) {
        Comentario comentario = comentarioDAO.findById(comentarioId).orElseThrow(() -> new NotFoundException(COMMENT_NOTEXISTS));

        if (!getCurrentUsername().equals(comentario.getUsuario().getUsername()))
            throw new ForbiddenException(USER_FORBIDDEN);

        actividadService.guardarActividad(comentario.getUsuario(), TipoActividad.BORRAR_COMENTARIO, comentarioId,
                comentario.getMovie().getTitle(), comentario.getMovie().getPosterPath(),
                "Comentario eliminado " + comentario.getContenido());

        comentarioDAO.delete(comentario);
    }

    private Movie getMovie(Long movieId) {
        return movieDAO.findById(movieId)
                .orElseGet(() -> {
                    try {
                        MovieDTO movieDTO = tmdbService.getMovieById(movieId);

                        return movieDTO != null ? MovieMapper.toEntity(movieDTO) : null;
                    } catch (IOException e) {
                        throw new BadGatewayException(TMDB_ERROR);
                    }
                });
    }


}

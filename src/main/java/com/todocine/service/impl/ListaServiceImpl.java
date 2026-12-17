package com.todocine.service.impl;

import com.abeltran.service.impl.BaseServiceImpl;
import com.todocine.dao.ListaDAO;
import com.todocine.dao.MovieDAO;
import com.todocine.dao.UsuarioDAO;
import com.todocine.dto.request.ListaReqDTO;
import com.todocine.dto.response.ListaDTO;
import com.todocine.dto.response.MovieDTO;
import com.todocine.dto.response.MovieListaDTO;
import com.todocine.dto.response.Paginator;
import com.todocine.entities.Lista;
import com.todocine.entities.Movie;
import com.todocine.entities.Usuario;
import com.todocine.enums.TipoActividad;
import com.abeltran.exceptions.*;
import com.todocine.service.ActividadService;
import com.todocine.service.ListaService;
import com.todocine.service.TMDBService;
import com.todocine.utils.mapper.ListaMapper;
import com.todocine.utils.mapper.MovieListaMapper;
import com.todocine.utils.mapper.MovieMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static com.todocine.utils.Constants.*;

@Service
public class ListaServiceImpl extends BaseServiceImpl implements ListaService {

    @Autowired
    private ListaDAO listaDAO;

    @Autowired
    private MovieDAO movieDAO;

    @Autowired
    private UsuarioDAO usuarioDAO;

    @Autowired
    private TMDBService tmdbService;

    @Autowired
    private ActividadService actividadService;

    @Override
    public Paginator<ListaDTO> getListasUser(String username, Integer page) {
        Paginator<ListaDTO> paginator = new Paginator<>();
        Pageable pageable = PageRequest.of(page - 1, LISTAS_PAGE_SIZE);

        if (getCurrentUsername().equals(username)) {
            Page<Lista> listasPage = listaDAO.findByUsuarioUsername(username, pageable);

            if (listasPage.hasContent()) {
                List<ListaDTO> results = listasPage.getContent().stream()
                        .map(ListaMapper::toDTO)
                        .toList();

                paginator.setResults(results);
                paginator.setPage(page);
                paginator.setTotalPages(listasPage.getTotalPages());
                paginator.setTotalResults((int) listasPage.getTotalElements());
            }

            return paginator;
        } else {
            throw new ForbiddenException(USER_FORBIDDEN);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ListaDTO getListaById(Long id) {

        Lista lista = listaDAO.findById(id)
                .orElseThrow(() -> new NotFoundException(LISTA_NOT_FOUND));

        Usuario usuario = lista.getUsuario();

        if ((usuario != null && getCurrentUsername().equals(usuario.getUsername())) || lista.getPublica()) {

            return ListaMapper.toDTO(lista);

        } else {
            throw new ForbiddenException(USER_FORBIDDEN);
        }


    }

    @Override
    @Transactional
    public ListaDTO createLista(ListaReqDTO listaDTO) {
        Usuario usuario = usuarioDAO.findById(listaDTO.getUsername()).orElse(null);

        if (usuario == null || !getCurrentUsername().equals(usuario.getUsername())) {
            throw new ForbiddenException(USER_FORBIDDEN);
        }

        Lista lista = new Lista();
        lista.setNombre(listaDTO.getNombre());
        lista.setDescripcion(listaDTO.getDescripcion());
        lista.setUsuario(usuario);
        lista.setPublica(false);

        listaDAO.save(lista);

        actividadService.guardarActividad(usuario, TipoActividad.CREACION_LISTA, lista.getId(), lista.getNombre(),
                null, lista.getDescripcion());

        return ListaMapper.toDTO(lista);
    }

    @Override
    @Transactional
    public ListaDTO updateLista(Long id, ListaReqDTO listaDTO) {
        Usuario usuario = usuarioDAO.findById(listaDTO.getUsername()).orElse(null);

        if (usuario == null || !getCurrentUsername().equals(usuario.getUsername()))
            throw new ForbiddenException(USER_FORBIDDEN);

        if (!id.equals(listaDTO.getId())) {
            throw new BadRequestException(ID_NOT_MATCH);
        }

        Lista listaExistente = listaDAO.findById(id)
                .orElseThrow(() -> new NotFoundException(LISTA_NOT_FOUND));

        TipoActividad tipoActividad = getTipoActividad(listaExistente, listaDTO);
        String detalleExtra = buildDetalleExtra(listaExistente, listaDTO, tipoActividad);

        listaExistente.setNombre(listaDTO.getNombre());
        listaExistente.setDescripcion(listaDTO.getDescripcion());
        listaExistente.setPublica(listaDTO.getPublica() != null && listaDTO.getPublica());

        listaDAO.save(listaExistente);

        actividadService.guardarActividad(usuario, tipoActividad, listaExistente.getId(), listaExistente.getNombre(),
                null, detalleExtra);

        return ListaMapper.toDTO(listaExistente);
    }

    private TipoActividad getTipoActividad(Lista existing, ListaReqDTO dto) {
        boolean changedNombre = !existing.getNombre().equals(dto.getNombre());
        boolean changedDesc = !existing.getDescripcion().equals(dto.getDescripcion());

        if (changedNombre && changedDesc) return TipoActividad.NOMBRE_DESC_LISTA;
        else if (changedNombre) return TipoActividad.NOMBRE_LISTA;
        else if (changedDesc) return TipoActividad.DESCRIPCION_LISTA;

        return TipoActividad.PUBLICAR_LISTA;

    }

    private String buildDetalleExtra(Lista existing, ListaReqDTO dto, TipoActividad tipoActividad) {
        return switch (tipoActividad) {
            case PUBLICAR_LISTA -> dto.getPublica() ? "Lista " + existing.getNombre() + " publicada" : "Lista " + existing.getNombre() + " ocultada";
            case NOMBRE_DESC_LISTA -> "Editado el nombre y la descripción de la lista " + existing.getNombre() + " a " + dto.getNombre();
            case NOMBRE_LISTA -> "Editado el nombre de la lista " + existing.getNombre() + " a " + dto.getNombre();
            case DESCRIPCION_LISTA -> "Editada la descripción de la lista " + existing.getNombre() + ": " + dto.getDescripcion();
            default -> "";
        };
    }

    @Override
    @Transactional
    public void deleteLista(Long id) {
        Lista lista = listaDAO.findById(id)
                .orElseThrow(() -> new NotFoundException(LISTA_NOT_FOUND));

        if (!lista.getUsuario().getUsername().equals(getCurrentUsername()))
            throw new ForbiddenException(USER_FORBIDDEN);

        actividadService.guardarActividad(lista.getUsuario(), TipoActividad.BORRADA_LISTA, null, lista.getNombre(),
                null, "Lista eliminada");

        listaDAO.delete(lista);
    }

    @Override
    @Transactional
    public MovieListaDTO addMovieToList(Long listaId, Long movieId) {

        Lista lista = listaDAO.findById(listaId)
                .orElseThrow(() -> new NotFoundException(LISTA_NOT_FOUND));

        if (getCurrentUsername().equals(lista.getUsuario().getUsername())) {
            Movie movie = movieDAO.findById(movieId).orElse(null);

            if (movie == null) {
                try {
                    MovieDTO movieDTO = tmdbService.getMovieById(movieId);

                    if (movieDTO.getId() == null) {
                        throw new NotFoundException(MOVIE_NOTFOUND);
                    }

                    movie = createMovie(movieDTO);

                } catch (IOException e) {
                    throw new BadGatewayException(TMDB_ERROR);
                }
            }

            if (!lista.getMovies().contains(movie)) {
                lista.getMovies().add(movie);
            }

            listaDAO.save(lista);

            actividadService.guardarActividad(lista.getUsuario(), TipoActividad.MOVIE_LISTA, lista.getId(), movie.getTitle(),
                    movie.getPosterPath(), "Pelicula añadida a la lista " + lista.getNombre());

            return MovieListaMapper.toDTO(movie);

        } else {
            throw new ForbiddenException(USER_FORBIDDEN);
        }

    }

    @Override
    @Transactional
    public void deleteMovieFromList(Long listaId, Long movieId) {
        Lista lista = listaDAO.findById(listaId)
                .orElseThrow(() -> new NotFoundException(LISTA_NOT_FOUND));

        if (getCurrentUsername().equals(lista.getUsuario().getUsername())) {
            Movie movie = lista.getMovies().stream().filter(m -> m.getId().equals(movieId)).findFirst().orElse(null);

            if (movie != null) lista.getMovies().remove(movie);
            else throw new NotFoundException(MOVIE_NOTFOUND);

            actividadService.guardarActividad(lista.getUsuario(), TipoActividad.MOVIE_LISTA, lista.getId(), movie.getTitle(),
                    movie.getPosterPath(), "Pelicula eliminada de la lista " + lista.getNombre());

            listaDAO.save(lista);
        } else {
            throw new ForbiddenException(USER_FORBIDDEN);
        }
    }

    @Override
    public Paginator<ListaDTO> getListasPublicas(Integer page) {
        Paginator<ListaDTO> paginator = new Paginator<>();

        Pageable pageable = PageRequest.of(page - 1, LISTAS_PAGE_SIZE);
        Page<Lista> listasPage = listaDAO.findByPublica(true, pageable);

        if (listasPage.hasContent()) {
            List<ListaDTO> results = listasPage.getContent().stream()
                    .map(ListaMapper::toDTO)
                    .toList();

            paginator.setResults(results);
            paginator.setPage(page);
            paginator.setTotalPages(listasPage.getTotalPages());
            paginator.setTotalResults((int) listasPage.getTotalElements());
        }

       return paginator;
    }

    @Override
    @Transactional(readOnly = true)
    public Paginator<MovieListaDTO> getMoviesByLista(Long listaId, String orderBy, String direction, Integer pagina) {
        Paginator<MovieListaDTO> paginator = new Paginator<>();
        List<MovieListaDTO> movieListaDTOS = new ArrayList<>();

        Lista lista = listaDAO.findById(listaId)
                .orElseThrow(() -> new NotFoundException(LISTA_NOT_FOUND));

        if (getCurrentUsername().equals(lista.getUsuario().getUsername()) || "S".equals(lista.getPublica())) {

            Paginator<Movie> moviePage = listaDAO.getMoviesByListaId(listaId, orderBy, direction, MOVIELIST_PAGE_SIZE, pagina);

            if (!moviePage.getResults().isEmpty()) {
                movieListaDTOS = moviePage.getResults().stream()
                        .map(MovieListaMapper::toDTO)
                        .toList();
            }

            if (!movieListaDTOS.isEmpty()) {
                paginator.setPage(moviePage.getPage());
                paginator.setResults(movieListaDTOS);
                paginator.setTotalResults(moviePage.getTotalResults());
                paginator.setTotalPages(moviePage.getTotalPages());
            }

            return paginator;

        } else {
            throw new ForbiddenException(USER_FORBIDDEN);
        }
    }

    private Movie createMovie(MovieDTO movieDTO) {
        Movie nuevaMovie = MovieMapper.toEntity(movieDTO);
        movieDAO.insertIfAbsent(nuevaMovie);
        return movieDAO.findById(nuevaMovie.getId()).get();

    }
}

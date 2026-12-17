package com.todocine;

import com.abeltran.exceptions.ForbiddenException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.todocine.dao.*;
import com.todocine.dto.request.ListaReqDTO;
import com.todocine.dto.response.MovieDTO;
import com.todocine.dto.response.MovieListaDTO;
import com.todocine.dto.response.Paginator;
import com.todocine.entities.Lista;
import com.todocine.entities.Movie;
import com.todocine.entities.Usuario;
import com.todocine.service.TMDBService;
import com.todocine.utils.mapper.MovieMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CheckListaTest {

    @Autowired
    private PremioDAO premioDAO;

    @Autowired
    private CategoriaDAO categoriaDAO;

    @Autowired
    private CategoriaPremioDAO categoriaPremioDAO;

    @Autowired
    private MovieDAO movieDAO;

    @Autowired
    private ValoracionListaDAO valoracionListaDAO;

    @Autowired
    private UsuarioMovieDAO favoritosDAO;

    @Autowired
    private GanadorDAO ganadorDAO;

    @Autowired
    private ListaDAO listaDAO;

    @Autowired
    private ComentarioDAO comentarioDAO;

    @Autowired
    private TMDBService tmdbService;

    @Autowired
    private UsuarioDAO usuarioDAO;

    @Autowired
    private MockMvc mockMvc;

    private Usuario usuario;

    private Lista lista;

    @Autowired
    private ObjectMapper objectMapper;


    @BeforeAll
    void setUp() {
        ganadorDAO.deleteAll();
        categoriaPremioDAO.deleteAll();
        categoriaDAO.deleteAll();
        premioDAO.deleteAll();
        favoritosDAO.deleteAll();
        valoracionListaDAO.deleteAll();
        listaDAO.deleteAll();
        movieDAO.deleteAll();
        comentarioDAO.deleteAll();

        Movie movie = null;

        try {
            MovieDTO movieDTO = tmdbService.getMovieById(906126L);
            movie = MovieMapper.toEntity(movieDTO);
            movieDAO.save(movie);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        usuario = new Usuario("test", "1234");
        usuario.setRol("USUARIO");
        usuarioDAO.save(usuario);

        lista = buildLista(null, "de prueba", usuario, true);

        listaDAO.save(lista);


    }

    private Lista buildLista(Long id, String nombre, Usuario usuario, Boolean publica) {
        Lista lista = new Lista();
        lista.setId(id);
        lista.setNombre(nombre);
        lista.setDescripcion("Descripción de prueba");
        lista.setUsuario(usuario);
        lista.setPublica(publica);
        return lista;
    }

    @Test
    void getListaById() {

        try {
            mockMvc.perform(get("/listas/" + lista.getId())
                            .with(authentication(new UsernamePasswordAuthenticationToken(usuario, usuario.getPassword(), usuario.getAuthorities()))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nombre").value("de prueba"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void crearLista() {
        ListaReqDTO reqDTO = new ListaReqDTO();
        reqDTO.setUsername("test");
        reqDTO.setNombre("Sci-Fi");
        reqDTO.setDescripcion("Clásicos");

        try {
            mockMvc.perform(post("/listas")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(reqDTO))
                            .with(authentication(new UsernamePasswordAuthenticationToken(usuario, usuario.getPassword(), usuario.getAuthorities()))))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.nombre").value("Sci-Fi"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void createLista_usuarioDistinto_forbidden() {

        ListaReqDTO reqDTO = new ListaReqDTO();
        reqDTO.setUsername("abeltran");
        reqDTO.setNombre("Sci-Fi");
        reqDTO.setDescripcion("Clásicos");

        try {
            mockMvc.perform(post("/listas")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(reqDTO))
                            .with(authentication(new UsernamePasswordAuthenticationToken(usuario, usuario.getPassword(), usuario.getAuthorities()))))
                    .andExpect(status().isForbidden());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void getMoviesByLista_propietarioConPeliculas_ok() {

        Movie movie = new Movie();
        movie.setId(13L);
        movie.setTitle("Fantasía");
        movie.setReleaseDate(LocalDate.now());

        movieDAO.save(movie);

        lista.setMovies(List.of(movie));

        listaDAO.save(lista);

        try {
            mockMvc.perform(get("/listas/" + lista.getId() + "/movies?orderBy=&direction=&page=1")
                            .with(authentication(new UsernamePasswordAuthenticationToken(usuario, usuario.getPassword(), usuario.getAuthorities()))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.results[0].title").value("Fantasía"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void getMoviesByLista_privadaOtroUsuario_forbidden() {
        Movie movie = new Movie();
        movie.setId(13L);
        movie.setTitle("Fantasía");
        movie.setReleaseDate(LocalDate.now());
        movieDAO.save(movie);

        lista.setMovies(List.of(movie));
        lista.setPublica(false);
        listaDAO.save(lista);

        Usuario usuario1 = new Usuario("abeltran");
        usuario1.setPassword("1234");
        usuario1.setRol("USUARIO");

        try {
            mockMvc.perform(get("/listas/" + lista.getId() + "/movies?orderBy=&direction=&page=1")
                            .with(authentication(new UsernamePasswordAuthenticationToken(usuario1, usuario1.getPassword(), usuario1.getAuthorities()))))
                    .andExpect(status().isForbidden());

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}

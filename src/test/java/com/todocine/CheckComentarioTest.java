package com.todocine;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todocine.dao.*;
import com.todocine.dto.VotoComentarioDTO;
import com.todocine.dto.request.ComentarioReqDTO;
import com.todocine.dto.response.ComentarioDTO;
import com.todocine.entities.*;
import com.todocine.enums.TipoVoto;
import com.todocine.service.TMDBService;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CheckComentarioTest {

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
    private Comentario comentario;
    private Movie movie;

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
        comentarioDAO.deleteAll();
        movieDAO.deleteAll();

        usuario = new Usuario("test", "1234");
        usuario.setRol("USUARIO");
        usuarioDAO.save(usuario);

        movie = new Movie();
        movie.setId(906126L);
        movie.setTitle("La sociedad de la nieve");
        movie.setPosterPath("/poster.jpg");
        movieDAO.save(movie);

        comentario = new Comentario();
        comentario.setId(null);
        comentario.setUsuario(usuario);
        comentario.setMovie(movie);
        comentario.setContenido("Comentario original");
        comentario.setFechaCreacion(LocalDateTime.now());
        comentario.setVotes(new ArrayList<>());
        comentarioDAO.save(comentario);
    }

    @Test
    void getComentarioReplies_ok() {
        Comentario reply = new Comentario();
        reply.setId(null);
        reply.setUsuario(usuario);
        reply.setMovie(movie);
        reply.setParent(comentario);
        reply.setContenido("Respuesta");
        reply.setFechaCreacion(LocalDateTime.now());
        reply.setVotes(new ArrayList<>());

        comentarioDAO.save(reply);

        try {
            mockMvc.perform(get("/comentarios/" + comentario.getId() + "/replies")
                            .with(authentication(new UsernamePasswordAuthenticationToken(usuario, usuario.getPassword(), usuario.getAuthorities()))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.[0].contenido").value("Respuesta"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void getComentarioReplies_notFound() {
        try {
            mockMvc.perform(get("/comentarios/1000/replies")
                            .with(authentication(new UsernamePasswordAuthenticationToken(usuario, usuario.getPassword(), usuario.getAuthorities()))))
                    .andExpect(status().isNotFound());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void insertarComentario_raizOk() {
        ComentarioReqDTO req = new ComentarioReqDTO();
        req.setUsername("test");
        req.setMovieId(13L);
        req.setContenido("Gran película");

        Movie movie = new Movie();
        movie.setId(13L);
        movie.setTitle("Fantasía");
        movie.setReleaseDate(LocalDate.now());

        movieDAO.save(movie);

        try {
            mockMvc.perform(post("/comentarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req))
                            .with(authentication(new UsernamePasswordAuthenticationToken(usuario, usuario.getPassword(), usuario.getAuthorities()))))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.contenido").value("Gran película"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void insertarComentario_usuarioDistinto_lanzaForbidden() {
        ComentarioReqDTO req = new ComentarioReqDTO();
        req.setUsername("otroUsuario");
        req.setMovieId(906126L);
        req.setContenido("Intento no autorizado");


        try {
            mockMvc.perform(post("/comentarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req))
                            .with(authentication(new UsernamePasswordAuthenticationToken(usuario, usuario.getPassword(), usuario.getAuthorities()))))
                    .andExpect(status().isForbidden());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void insertarComentario_duplicado_lanzaConflict() {
        ComentarioReqDTO req = new ComentarioReqDTO();
        req.setUsername("test");
        req.setMovieId(906126L);
        req.setContenido("Repetido");

        try {
            mockMvc.perform(post("/comentarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req))
                            .with(authentication(new UsernamePasswordAuthenticationToken(usuario, usuario.getPassword(), usuario.getAuthorities()))))
                    .andExpect(status().isConflict());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    @Test
    void votarComentario_nuevoVotoOk() {
        VotoComentarioDTO req = new VotoComentarioDTO();
        req.setComentarioId(comentario.getId());
        req.setUsername("test");
        req.setVoto(TipoVoto.LIKE.getValue());

        try {
            mockMvc.perform(put("/comentarios/" + comentario.getId() + "/votos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req))
                            .with(authentication(new UsernamePasswordAuthenticationToken(usuario, usuario.getPassword(), usuario.getAuthorities()))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.votes[0].voto").value(TipoVoto.LIKE.getValue()));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void votarComentario_actualizaVotoExistente() {
        VotoComentarioId votoId = new VotoComentarioId(comentario, usuario);
        VotoComentario votoExistente = new VotoComentario(votoId);
        votoExistente.setTipo(TipoVoto.LIKE);
        comentario.getVotes().add(votoExistente);

        comentarioDAO.save(comentario);

        VotoComentarioDTO req = new VotoComentarioDTO();
        req.setComentarioId(comentario.getId());
        req.setUsername("test");
        req.setVoto(TipoVoto.DISLIKE.getValue());

        try {
            mockMvc.perform(put("/comentarios/" + comentario.getId() + "/votos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req))
                            .with(authentication(new UsernamePasswordAuthenticationToken(usuario, usuario.getPassword(), usuario.getAuthorities()))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.votes[0].voto").value(TipoVoto.DISLIKE.getValue()));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

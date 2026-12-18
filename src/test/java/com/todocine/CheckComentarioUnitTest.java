package com.todocine;

import com.abeltran.exceptions.ConflictException;
import com.abeltran.exceptions.ForbiddenException;
import com.abeltran.exceptions.NotFoundException;
import com.todocine.dao.ComentarioDAO;
import com.todocine.dao.MovieDAO;
import com.todocine.dto.VotoComentarioDTO;
import com.todocine.dto.request.ComentarioReqDTO;
import com.todocine.dto.response.ComentarioDTO;
import com.todocine.entities.*;
import com.todocine.enums.TipoActividad;
import com.todocine.enums.TipoVoto;
import com.todocine.service.ActividadService;
import com.todocine.service.impl.ComentarioServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SpringBootTest
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CheckComentarioUnitTest {

    @Mock
    private ComentarioDAO comentarioDAO;

    @Mock
    private MovieDAO movieDAO;

    @Mock
    private ActividadService actividadService;

    @InjectMocks
    private ComentarioServiceImpl comentarioService;

    private Usuario usuario;
    private Movie movie;
    private Comentario comentario;

    @BeforeEach
    void setUp() {
        usuario = new Usuario("test", "1234");

        movie = new Movie();
        movie.setId(906126L);
        movie.setTitle("La sociedad de la nieve");
        movie.setPosterPath("/poster.jpg");

        comentario = new Comentario();
        comentario.setId(10L);
        comentario.setUsuario(usuario);
        comentario.setMovie(movie);
        comentario.setContenido("Comentario original");
        comentario.setFechaCreacion(LocalDateTime.now().minusHours(2));
        comentario.setVotes(new ArrayList<>());
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void mockAuthenticatedUser(Usuario principal) {
        Authentication authentication = Mockito.mock(Authentication.class);
        Mockito.lenient().when(authentication.getPrincipal()).thenReturn(principal);
        Mockito.lenient().when(authentication.getName()).thenReturn(principal != null ? principal.getUsername() : null);

        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        Mockito.lenient().when(securityContext.getAuthentication()).thenReturn(authentication);

        SecurityContextHolder.setContext(securityContext);
    }

    // --- getComentarioReplies ---

    @Test
    void getComentarioReplies_ok() {
        Comentario reply = new Comentario();
        reply.setId(11L);
        reply.setUsuario(usuario);
        reply.setMovie(movie);
        reply.setParent(comentario);
        reply.setContenido("Respuesta");
        reply.setFechaCreacion(LocalDateTime.now());
        reply.setVotes(new ArrayList<>());

        when(comentarioDAO.findById(10L)).thenReturn(Optional.of(comentario));
        when(comentarioDAO.findByParentIdOrderByFechaCreacionDesc(10L)).thenReturn(List.of(reply));

        List<ComentarioDTO> result = comentarioService.getComentarioReplies(10L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(11L, result.get(0).getId());
        assertEquals("Respuesta", result.get(0).getContenido());
    }

    @Test
    void getComentarioReplies_notFound() {
        when(comentarioDAO.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> comentarioService.getComentarioReplies(999L));
        verify(comentarioDAO, never()).findByParentIdOrderByFechaCreacionDesc(any());
    }

    // --- insertarComentario ---

    @Test
    void insertarComentario_raizOk() {
        mockAuthenticatedUser(usuario);

        ComentarioReqDTO req = new ComentarioReqDTO();
        req.setUsername("test");
        req.setMovieId(906126L);
        req.setContenido("Gran película");

        when(movieDAO.findById(906126L)).thenReturn(Optional.of(movie));
        when(comentarioDAO.existsByUsuario_UsernameAndMovie_IdAndParentIsNull("test", 906126L))
                .thenReturn(false);
        when(comentarioDAO.save(any(Comentario.class))).thenAnswer(inv -> {
            Comentario c = inv.getArgument(0);
            c.setId(100L);
            return c;
        });

        ComentarioDTO result = comentarioService.insertarComentario(req);

        assertNotNull(result);
        assertEquals("Gran película", result.getContenido());
        verify(comentarioDAO).save(any(Comentario.class));
        verify(actividadService).guardarActividad(
                any(Usuario.class),
                eq(TipoActividad.POST_COMENTARIO),
                eq(100L),
                eq("La sociedad de la nieve"),
                eq("/poster.jpg"),
                eq("Comentario en la película 906126")
        );
    }

    @Test
    void insertarComentario_usuarioDistinto_lanzaForbidden() {
        mockAuthenticatedUser(usuario);

        ComentarioReqDTO req = new ComentarioReqDTO();
        req.setUsername("otroUsuario");
        req.setMovieId(906126L);
        req.setContenido("Intento no autorizado");

        assertThrows(ForbiddenException.class, () -> comentarioService.insertarComentario(req));
        verify(comentarioDAO, never()).save(any());
    }


    @Test
    void insertarComentario_duplicado_lanzaConflict() {
        mockAuthenticatedUser(usuario);

        ComentarioReqDTO req = new ComentarioReqDTO();
        req.setUsername("test");
        req.setMovieId(906126L);
        req.setContenido("Repetido");

        when(movieDAO.findById(906126L)).thenReturn(Optional.of(movie));
        when(comentarioDAO.existsByUsuario_UsernameAndMovie_IdAndParentIsNull("test", 906126L))
                .thenReturn(true);

        assertThrows(ConflictException.class, () -> comentarioService.insertarComentario(req));
        verify(comentarioDAO, never()).save(any());
    }

    // --- votarComentario ---

    @Test
    void votarComentario_nuevoVotoOk() {
        mockAuthenticatedUser(usuario);

        VotoComentarioDTO dto = new VotoComentarioDTO();
        dto.setComentarioId(10L);
        dto.setUsername("test");
        dto.setVoto(TipoVoto.LIKE.getValue());

        when(comentarioDAO.findById(10L)).thenReturn(Optional.of(comentario));
        when(comentarioDAO.save(any(Comentario.class))).thenAnswer(inv -> inv.getArgument(0));

        ComentarioDTO result = comentarioService.votarComentario(10L, dto);

        assertNotNull(result);
        assertFalse(comentario.getVotes().isEmpty());
        assertEquals(TipoVoto.LIKE, comentario.getVotes().get(0).getTipo());
        verify(comentarioDAO).save(comentario);
        verify(actividadService).guardarActividad(
                any(Usuario.class),
                eq(TipoActividad.VOTAR_COMENTARIO),
                eq(10L),
                eq("La sociedad de la nieve"),
                eq("/poster.jpg"),
                eq("Voto para el comentario " + TipoVoto.LIKE.getName())
        );
    }

    @Test
    void votarComentario_actualizaVotoExistente() {
        mockAuthenticatedUser(usuario);

        VotoComentarioId votoId = new VotoComentarioId(comentario, usuario);
        VotoComentario votoExistente = new VotoComentario(votoId);
        votoExistente.setTipo(TipoVoto.LIKE);
        comentario.getVotes().add(votoExistente);

        VotoComentarioDTO dto = new VotoComentarioDTO();
        dto.setComentarioId(10L);
        dto.setUsername("test");
        dto.setVoto(TipoVoto.DISLIKE.getValue());

        when(comentarioDAO.findById(10L)).thenReturn(Optional.of(comentario));
        when(comentarioDAO.save(any(Comentario.class))).thenAnswer(inv -> inv.getArgument(0));

        comentarioService.votarComentario(10L, dto);

        assertEquals(1, comentario.getVotes().size());
        assertEquals(TipoVoto.DISLIKE, comentario.getVotes().get(0).getTipo());
    }
}

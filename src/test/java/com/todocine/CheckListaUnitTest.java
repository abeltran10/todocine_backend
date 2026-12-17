package com.todocine;

import com.todocine.dao.ListaDAO;
import com.todocine.dao.UsuarioDAO;
import com.todocine.dto.response.ListaDTO;
import com.todocine.dto.request.ListaReqDTO;
import com.todocine.dto.response.MovieListaDTO;
import com.todocine.dto.response.Paginator;
import com.todocine.entities.Lista;
import com.todocine.entities.Movie;
import com.todocine.enums.TipoActividad;
import com.todocine.entities.Usuario;
import com.abeltran.exceptions.ForbiddenException;
import com.abeltran.exceptions.NotFoundException;
import com.todocine.service.ActividadService;
import com.todocine.service.impl.ListaServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SpringBootTest
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CheckListaUnitTest {

    private static final Logger LOG = LoggerFactory.getLogger(CheckListaUnitTest.class);

    @Mock
    private ListaDAO listaDAO;

    @Mock
    private UsuarioDAO usuarioDAO;

    @Mock
    private ActividadService actividadService;

    @InjectMocks
    private ListaServiceImpl listaService;

    private Usuario owner;
    private Usuario otherUser;

    @BeforeEach
    void setUp() {
        LOG.info("setUp");
        owner = new Usuario("abeltran");
        otherUser = new Usuario("test");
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

    private Lista buildLista(Long id, String nombre, Usuario usuario, Boolean publica) {
        Lista lista = new Lista();
        lista.setId(id);
        lista.setNombre(nombre);
        lista.setDescripcion("Descripción de prueba");
        lista.setUsuario(usuario);
        lista.setPublica(publica);
        return lista;
    }

    // --- getListaById ---

    @Test
    void getListaById_publicaOtroUsuario_ok() {
        LOG.info("getListaById_publicaOtroUsuario_ok");
        mockAuthenticatedUser(otherUser);

        Lista lista = buildLista(1L, "Favoritas", owner, true);
        when(listaDAO.findById(1L)).thenReturn(Optional.of(lista));

        ListaDTO result = listaService.getListaById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Favoritas", result.getNombre());
    }

    @Test
    void getListaById_privadaOtroUsuario_forbidden() {
        LOG.info("getListaById_privadaOtroUsuario_forbidden");
        mockAuthenticatedUser(otherUser);

        Lista lista = buildLista(2L, "Privada", owner, false);
        when(listaDAO.findById(2L)).thenReturn(Optional.of(lista));

        assertThrows(ForbiddenException.class, () -> listaService.getListaById(2L));
    }

    @Test
    void getListaById_noExiste_notFound() {
        LOG.info("getListaById_noExiste_notFound");
        mockAuthenticatedUser(owner);

        when(listaDAO.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> listaService.getListaById(99L));
    }

    // --- createLista ---

    @Test
    void createLista_mismoUsuario_ok() {
        LOG.info("createLista_mismoUsuario_ok");
        mockAuthenticatedUser(owner);

        ListaReqDTO reqDTO = new ListaReqDTO();
        reqDTO.setUsername("abeltran");
        reqDTO.setNombre("Sci-Fi");
        reqDTO.setDescripcion("Clásicos");

        when(usuarioDAO.findById("abeltran")).thenReturn(Optional.of(owner));
        when(listaDAO.save(any(Lista.class))).thenAnswer(invocation -> {
            Lista l = invocation.getArgument(0);
            l.setId(10L);
            return l;
        });

        ListaDTO created = listaService.createLista(reqDTO);

        assertNotNull(created);
        assertEquals("Sci-Fi", created.getNombre());
        assertEquals("Clásicos", created.getDescripcion());
        verify(listaDAO, times(1)).save(any(Lista.class));
        verify(actividadService, times(1)).guardarActividad(
                eq(owner),
                eq(TipoActividad.CREACION_LISTA),
                any(),
                eq("Sci-Fi"),
                isNull(),
                eq("Clásicos")
        );
    }

    @Test
    void createLista_usuarioDistinto_forbidden() {
        LOG.info("createLista_usuarioDistinto_forbidden");
        mockAuthenticatedUser(otherUser);

        ListaReqDTO reqDTO = new ListaReqDTO();
        reqDTO.setUsername("abeltran");
        reqDTO.setNombre("Lista ajena");

        when(usuarioDAO.findById("abeltran")).thenReturn(Optional.of(owner));

        assertThrows(ForbiddenException.class, () -> listaService.createLista(reqDTO));
        verify(listaDAO, never()).save(any());
    }

    // --- getMoviesByLista ---

    @Test
    void getMoviesByLista_propietarioConPeliculas_ok() {
        LOG.info("getMoviesByLista_propietarioConPeliculas_ok");
        mockAuthenticatedUser(owner);

        Lista lista = buildLista(5L, "Para ver", owner, false);
        when(listaDAO.findById(5L)).thenReturn(Optional.of(lista));

        Movie movie = new Movie();
        movie.setId(13L);
        movie.setTitle("Fantasía");
        movie.setReleaseDate(LocalDate.now());

        Paginator<Movie> moviePage = new Paginator<>();
        moviePage.setPage(1);
        moviePage.setTotalPages(1);
        moviePage.setTotalResults(1);
        moviePage.setResults(List.of(movie));

        when(listaDAO.getMoviesByListaId(eq(5L), eq("titulo"), eq("asc"), anyInt(), eq(1)))
                .thenReturn(moviePage);

        Paginator<MovieListaDTO> result = listaService.getMoviesByLista(5L, "titulo", "asc", 1);

        assertNotNull(result);
        assertEquals(1, result.getResults().size());
        assertEquals(13L, result.getResults().get(0).getId());
    }

    @Test
    void getMoviesByLista_privadaOtroUsuario_forbidden() {
        LOG.info("getMoviesByLista_privadaOtroUsuario_forbidden");
        mockAuthenticatedUser(otherUser);

        Lista lista = buildLista(5L, "Privada", owner, false);
        when(listaDAO.findById(5L)).thenReturn(Optional.of(lista));

        assertThrows(ForbiddenException.class,
                () -> listaService.getMoviesByLista(5L, "titulo", "asc", 1));
        verify(listaDAO, never()).getMoviesByListaId(any(), any(), any(), anyInt(), anyInt());
    }
}

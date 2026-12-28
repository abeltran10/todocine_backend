package com.todocine;

import com.todocine.dao.MovieDAO;
import com.todocine.dao.UsuarioMovieDAO;
import com.todocine.dto.response.MovieDTO;
import com.todocine.dto.response.MovieDetailDTO;
import com.todocine.dto.response.Paginator;
import com.todocine.entities.UserMovieId;
import com.todocine.entities.Usuario;
import com.todocine.service.TMDBService;
import com.todocine.service.impl.MovieServiceImpl;
import com.todocine.utils.Constants;
import com.todocine.utils.mapper.MovieMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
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

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
@SpringBootTest
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CheckMoviesUnitTest {
    public static Logger LOG = LoggerFactory.getLogger(CheckMoviesUnitTest.class);

    @Mock
    private MovieDAO movieDAO;

    @Mock
    private TMDBService tmdbService;

    @Mock
    private UsuarioMovieDAO usuarioMovieDAO;


    @InjectMocks
    private MovieServiceImpl movieService;

    private static MovieDTO movieDTO;

    private static Usuario usuario;

    @BeforeAll
    static void setUp() {
        LOG.info("setUp");

        movieDTO = new MovieDTO(13L, "Fantasía");

        usuario = new Usuario("abeltran", "1234");
        usuario.setRol("USUARIO");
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

    @Test
    void findMovieById() {
        LOG.info("findMovieById");


        mockAuthenticatedUser(usuario);

        MovieDTO movieDTO = new MovieDTO();
        movieDTO.setId(13L);
        movieDTO.setOriginalTitle("Fantasía");
        movieDTO.setReleaseDate("1965-01-01");

        UserMovieId userMovieId = new UserMovieId(usuario, MovieMapper.toEntity(movieDTO));

        try {
            Mockito.when(tmdbService.getMovieById(13L)).thenReturn(movieDTO);
            Mockito.when(usuarioMovieDAO.findById(userMovieId)).thenReturn(Optional.empty());
            Mockito.when(movieDAO.findById(13L)).thenReturn(Optional.empty());
            MovieDetailDTO movieDetailDTO = movieService.getMovieDetailById(13L);

            assertEquals(13L, movieDetailDTO.getId());
            assertEquals("Fantasía", movieDetailDTO.getOriginalTitle());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void findMovieByName() {
        LOG.info("findMovieByName");

        Map<String, Object> movieMap = new HashMap<>();
        Map<String, Object> results = new HashMap<>();

        Paginator<MovieDTO> moviePage = new Paginator<>();

        MovieDTO movieDTO1 = new MovieDTO();
        movieDTO1.setId(13L);
        movieDTO1.setOriginalTitle("Fantasía");

        moviePage.setResults(Arrays.asList(movieDTO1));
        moviePage.setPage(1);
        moviePage.setTotalPages(1);
        moviePage.setTotalResults(1);

        Map<String, String> filters = new HashMap<>();
        filters.put(Constants.MOVIE_NAME, "Fantasía");
        filters.put(Constants.MOVIE_STATUS, "");
        filters.put(Constants.MOVIE_REGION, "");

        try {
            Mockito.when(tmdbService.getMoviesByName("Fantasía", 1)).thenReturn(moviePage);
            Paginator<MovieDTO> paginator = movieService.getMovies(filters, 1);

            assertTrue(paginator.getResults() != null);
            assertEquals("Fantasía", paginator.getResults().get(0).getOriginalTitle());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

}

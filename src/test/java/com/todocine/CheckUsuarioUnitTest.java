package com.todocine;

import com.todocine.dao.UsuarioDAO;
import com.todocine.dto.request.UsuarioReqDTO;
import com.todocine.dto.response.UsuarioDTO;
import com.todocine.entities.Usuario;
import com.abeltran.exceptions.ConflictException;
import com.todocine.service.impl.UsuarioServiceImpl;
import com.todocine.utils.mapper.UserMapper;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
@SpringBootTest
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CheckUsuarioUnitTest {
    public static Logger LOG = LoggerFactory.getLogger(CheckUsuarioUnitTest.class);


    @Mock
    private UsuarioDAO usuarioDAO;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static UsuarioDTO usuarioDTO;

    @BeforeAll
    static void setUp() {
        LOG.info("setUp");

        usuarioDTO = new UsuarioDTO("test", "1234");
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
    void createSameUser() {
        LOG.info("createSameUser");

        Usuario usuario = UserMapper.toEntity(usuarioDTO);
        usuario.setPassword(passwordEncoder.encode(usuarioDTO.getPassword()));

        UsuarioReqDTO usuarioReqDTO = new UsuarioReqDTO(usuarioDTO.getUsername(), usuarioDTO.getPassword());

        Mockito.when(usuarioDAO.findById("test")).thenReturn(Optional.of(usuario));



        try {
            usuarioService.insertUsuario(usuarioReqDTO);
        } catch (ConflictException ex) {
            LOG.info(ex.getMessage());
            assertTrue(ex.getMessage().contains("Un usuario con ese nombre ya existe"));
        }
    }

    @Test
    void updateUser() {
        LOG.info("updateUser");

        Usuario usuario = UserMapper.toEntity(usuarioDTO);
        usuario.setPassword(passwordEncoder.encode(usuarioDTO.getPassword()));

        mockAuthenticatedUser(usuario);

        Mockito.when(usuarioDAO.findById(usuarioDTO.getUsername())).thenReturn(Optional.of(usuario));

        UsuarioReqDTO usuarioReqDTO = new UsuarioReqDTO(usuarioDTO.getUsername(), "abcd");

        UsuarioDTO usuarioDTO1 = usuarioService.updateUsuario(usuarioReqDTO.getUsername(), usuarioReqDTO);

        assertEquals("test", usuarioDTO.getUsername());

    }


}

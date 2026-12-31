package com.todocine.service.impl;

import com.abeltran.exceptions.BadRequestException;
import com.abeltran.exceptions.NotFoundException;
import com.abeltran.service.impl.BaseServiceImpl;
import com.todocine.dao.UsuarioDAO;
import com.todocine.dto.request.SeguidorReqDTO;
import com.todocine.dto.response.SeguidorDTO;
import com.todocine.entities.Usuario;
import com.todocine.service.UsuarioSeguidoresService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.todocine.utils.Constants.*;

@Service
public class UsuarioSeguidoresServiceImpl extends BaseServiceImpl implements UsuarioSeguidoresService {

    @Autowired
    private UsuarioDAO usuarioDAO;

    @Override
    @Transactional(readOnly = true)
    public SeguidorDTO getSiguiendo(String username) {
        Usuario usuario = usuarioDAO.findById(getCurrentUsername()).orElseThrow(RuntimeException::new);
        Usuario siguiendo = usuarioDAO.findById(username).orElseThrow(() -> new NotFoundException(USER_NOTFOUND));

        boolean follow = usuario.getSiguiendo().contains(siguiendo);

        SeguidorDTO seguidorDTO = new SeguidorDTO();
        seguidorDTO.setUsername(username);
        seguidorDTO.setSiguiendo(follow);

        return seguidorDTO;
    }

    @Override
    @Transactional
    public SeguidorDTO updateSiguiendo(String username, SeguidorReqDTO seguidorReqDTO) {
        Usuario siguiendo = usuarioDAO.findById(username).orElseThrow(() -> new NotFoundException(USER_NOTFOUND));
        Usuario usuario = usuarioDAO.findById(getCurrentUsername()).orElseThrow(RuntimeException::new);

        if (seguidorReqDTO.getSiguiendo() != null && seguidorReqDTO.getSiguiendo()) {
            if (!usuario.getSiguiendo().contains(siguiendo)) {
                siguiendo.getSeguidores().add(usuario);
            } else {
                throw new BadRequestException(ALREADY_FOLLOWED_USER);
            }
        } else {
            boolean eliminado = siguiendo.getSeguidores().remove(usuario);

            if (!eliminado) throw new BadRequestException(ALREADY_UNFOLLOWED_USER);
        }

        usuarioDAO.save(usuario);

        SeguidorDTO seguidorDTO = new SeguidorDTO();
        seguidorDTO.setUsername(username);
        seguidorDTO.setSiguiendo(seguidorReqDTO.getSiguiendo());

        return seguidorDTO;
    }
}

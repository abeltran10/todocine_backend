package com.todocine.service;

import com.todocine.dto.request.ComentarioReqDTO;
import com.todocine.dto.request.VotoComentarioReqDTO;
import com.todocine.dto.response.ComentarioDTO;

import java.util.List;

public interface ComentarioService {
    List<ComentarioDTO> getComentariosByMovie(Long id);

    List<ComentarioDTO> getComentarioReplies(Long id);

    ComentarioDTO insertarComentario(ComentarioReqDTO comentarioReqDTO);

    ComentarioDTO updateComentario(Long comentarioId, ComentarioReqDTO comentarioReqDTO);

    ComentarioDTO votarComentario(Long id, VotoComentarioReqDTO votoComentarioReqDTO);

    void deleteComenatario(Long comentarioId);
}

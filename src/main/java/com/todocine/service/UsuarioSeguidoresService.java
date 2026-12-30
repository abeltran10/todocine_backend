package com.todocine.service;

import com.todocine.dto.request.SeguidorReqDTO;
import com.todocine.dto.response.SeguidorDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

public interface UsuarioSeguidoresService {


    SeguidorDTO getSiguiendo(String username);

    SeguidorDTO updateSiguiendo(String username, SeguidorReqDTO seguidorReqDTO);
}

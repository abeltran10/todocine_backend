package com.todocine.controller;

import com.todocine.dto.request.SeguidorReqDTO;
import com.todocine.dto.response.SeguidorDTO;
import com.todocine.service.UsuarioSeguidoresService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("usuarios/{username}/siguiendo")
@Validated // <-- CRUCIAL para que ConstraintViolationException funcione en parámetros
public class UsuarioSeguidoresController {

    @Autowired
    private UsuarioSeguidoresService usuarioSeguidoresService;

    @GetMapping
    public ResponseEntity<SeguidorDTO> getSiguiendo(@NotBlank @PathVariable("username") String username) {
        SeguidorDTO seguidorDTO = usuarioSeguidoresService.getSiguiendo(username);
        return ResponseEntity.ok(seguidorDTO);
    }

    @PutMapping
    public ResponseEntity<SeguidorDTO> updateSiguiendo(@NotBlank @PathVariable("username") String username,
                                                       @Valid @RequestBody SeguidorReqDTO seguidorReqDTO) {
        SeguidorDTO seguidorDTO = usuarioSeguidoresService.updateSiguiendo(username, seguidorReqDTO);
        return ResponseEntity.ok(seguidorDTO);
    }

}

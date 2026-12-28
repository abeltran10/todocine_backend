package com.todocine.controller;

import com.todocine.dto.response.ActividadDTO;
import com.todocine.dto.response.Paginator;
import com.todocine.service.ActividadService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.graphql.GraphQlProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("timeline")
@Validated // <-- CRUCIAL para que ConstraintViolationException funcione en parámetros
public class ActividadController {

    @Autowired
    private ActividadService actividadService;

    @GetMapping
    public ResponseEntity<Paginator<ActividadDTO>> getTimeline(@NotNull @Min(1) @RequestParam("page") Integer page) {
        Paginator<ActividadDTO> actividadPaginator = actividadService.getActividadSeguidores(page);
        return new ResponseEntity<>(actividadPaginator, HttpStatus.OK);
    }
}

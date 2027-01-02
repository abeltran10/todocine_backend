package com.todocine.utils.mapper;

import com.todocine.dto.response.ActividadDTO;
import com.todocine.entities.Actividad;

import java.time.format.DateTimeFormatter;

public class ActividadMapper {

    public static ActividadDTO toDTO(Actividad actividad) {
        ActividadDTO actividadDTO = new ActividadDTO();

        actividadDTO.setId(actividad.getId());
        actividadDTO.setTipo(actividad.getTipo().getName());
        actividadDTO.setReferenciaId(actividad.getReferenciaId());
        actividadDTO.setTituloReferencia(actividad.getTituloReferencia());
        actividadDTO.setPosterPath(actividad.getPosterPath());
        actividadDTO.setUsername(actividad.getUsuario().getUsername());
        actividadDTO.setDetalleExtra(actividad.getDetalleExtra());

        DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        String fecha = actividad.getFechaCreacion().format(formato);
        actividadDTO.setFechaCreacion(fecha);

        return actividadDTO;
    }
}

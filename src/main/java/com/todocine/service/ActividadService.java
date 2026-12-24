package com.todocine.service;

import com.todocine.dto.response.ActividadDTO;
import com.todocine.dto.response.Paginator;
import com.todocine.entities.Usuario;
import com.todocine.enums.TipoActividad;

public interface ActividadService {

    void guardarActividad(Usuario usuario, TipoActividad tipoActividad, Long referenciaId, String titulo,
                          String posterPath, String detalleExtra);

    Paginator<ActividadDTO> getActividadSeguidores(int page);
}

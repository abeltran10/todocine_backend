package com.todocine.dao;

import com.todocine.entities.Actividad;
import com.todocine.entities.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ActividadDAO extends JpaRepository<Actividad, Long> {
    Page<Actividad> findByUsuarioInOrderByFechaCreacionDesc(Collection<Usuario> siguiendo, Pageable pageable);
}

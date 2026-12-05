package com.todocine.dao;

import com.todocine.entities.Lista;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ListaDAO extends JpaRepository<Lista, Long>, ListaRepo {

    Page<Lista> findByUsuarioUsername(String username, Pageable pageable);

    Page<Lista> findByPublica(Boolean publica, Pageable pageable);

}

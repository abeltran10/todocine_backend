package com.todocine.entities;

import com.todocine.utils.BooleanToSiNoConverter;
import jakarta.persistence.Convert;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.Objects;

@Entity
@Table(name = "USUARIOMOVIE")
public class UsuarioMovie {

    @EmbeddedId
    private UserMovieId id;

    @Convert(converter = BooleanToSiNoConverter.class)
    private Boolean favoritos;

    @Convert(converter = BooleanToSiNoConverter.class)
    private Boolean vista;

    private Double voto;

    public UsuarioMovie() {
    }

    public UsuarioMovie(UserMovieId id) {
        this.id = id;
    }

    public UserMovieId getId() {
        return id;
    }

    public void setId(UserMovieId id) {
        this.id = id;
    }

    public Boolean getFavoritos() {
        return favoritos;
    }

    public void setFavoritos(Boolean favoritos) {
        this.favoritos = favoritos;
    }

    public Boolean getVista() {
        return vista;
    }

    public void setVista(Boolean vista) {
        this.vista = vista;
    }

    public Double getVoto() {
        return voto;
    }

    public void setVoto(Double voto) {
        this.voto = voto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UsuarioMovie userMovie = (UsuarioMovie) o;
        return id.equals(userMovie.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

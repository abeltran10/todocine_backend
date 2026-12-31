package com.todocine.enums;

public enum TipoActividad {
    FAVORITO_PELICULA(0, "FAVORITO_PELICULA"),
    PUNTUACION_PELICULA(1, "PUNTUACION_PELICULA"),
    VISTA_PELICULA(2, "VISTA_PELICULA"),
    RESPUESTA_COMENTARIO(3, "RESPUESTA_COMENTARIO"),
    VOTO_COMENTARIO(4, "VOTO_COMENTARIO"),
    CREACION_LISTA(5, "CREACION_LISTA"),
    PUBLICAR_LISTA(6, "PUBLICAR_LISTA"),
    NOMBRE_DESC_LISTA(7, "NOMBRE_DESC_LISTA"),
    NOMBRE_LISTA(8, "NOMBRE_LISTA"),
    DESCRIPCION_LISTA(9, "DESCRIPCION_LISTA"),
    MOVIE_LISTA(10, "MOVIE_LISTA"),
    VALORACION_LISTA(11, "VALORACION_LISTA"),
    POST_COMENTARIO(12, "POST_COMENTARIO"),
    UPDATE_COMENTARIO(13, "UPDATE_COMENTARIO");

    private final int value;
    private final String name;

    TipoActividad(int value, String name) {
        this.value = value;
        this.name = name;
    }

    public int getValue() {
        return this.value;
    }

    public String getName() {
        return this.name;
    }


}

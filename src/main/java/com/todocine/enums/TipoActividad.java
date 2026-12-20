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
    BORRADA_LISTA(10, "BORRADA_LISTA"),
    MOVIE_LISTA(11, "MOVIE_LISTA"),
    VALORACION_LISTA(12, "VALORACION_LISTA"),
    POST_COMENTARIO(13, "POST_COMENTARIO"),
    UPDATE_COMENTARIO(14, "UPDATE_COMENTARIO"),
    BORRAR_COMENTARIO(15, "BORRAR_COMENTARIO");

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

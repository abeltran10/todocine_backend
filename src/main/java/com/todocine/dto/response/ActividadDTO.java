package com.todocine.dto.response;

public class ActividadDTO {
    private Long id;

    private String username;

    private String tipo;

    private Long referenciaId;

    private String tituloReferencia;

    private String posterPath;

    private String detalleExtra;

    private String fechaCreacion;

    public ActividadDTO() {
    }

    public ActividadDTO(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Long getReferenciaId() {
        return referenciaId;
    }

    public void setReferenciaId(Long referenciaId) {
        this.referenciaId = referenciaId;
    }

    public String getTituloReferencia() {
        return tituloReferencia;
    }

    public void setTituloReferencia(String tituloReferencia) {
        this.tituloReferencia = tituloReferencia;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public void setPosterPath(String posterPath) {
        this.posterPath = posterPath;
    }

    public String getDetalleExtra() {
        return detalleExtra;
    }

    public void setDetalleExtra(String detalleExtra) {
        this.detalleExtra = detalleExtra;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}

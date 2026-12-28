package com.todocine.dto.request;

import jakarta.validation.constraints.NotNull;

public class VotoComentarioReqDTO {

    @NotNull
    private Long comentarioId;

    @NotNull
    private Integer voto;

    public VotoComentarioReqDTO() {
    }

    public Long getComentarioId() {
        return comentarioId;
    }

    public void setComentarioId(Long comentarioId) {
        this.comentarioId = comentarioId;
    }

    public Integer getVoto() {
        return voto;
    }

    public void setVoto(Integer voto) {
        this.voto = voto;
    }
}

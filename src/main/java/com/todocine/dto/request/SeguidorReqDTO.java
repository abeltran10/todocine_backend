package com.todocine.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SeguidorReqDTO {

    @NotNull
    private Boolean siguiendo;

    public SeguidorReqDTO() {
    }

    public Boolean getSiguiendo() {
        return siguiendo;
    }

    public void setSiguiendo(Boolean siguiendo) {
        this.siguiendo = siguiendo;
    }
}

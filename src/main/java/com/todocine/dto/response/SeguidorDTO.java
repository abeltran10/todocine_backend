package com.todocine.dto.response;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SeguidorDTO {

    @NotBlank
    private String username;

    @NotNull
    private Boolean siguiendo;

    public SeguidorDTO() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Boolean getSiguiendo() {
        return siguiendo;
    }

    public void setSiguiendo(Boolean siguiendo) {
        this.siguiendo = siguiendo;
    }
}

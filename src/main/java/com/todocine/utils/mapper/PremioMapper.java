package com.todocine.utils.mapper;

import com.todocine.dto.response.PremioDTO;
import com.todocine.entities.Premio;

public class PremioMapper {

   public static PremioDTO toDTO(Premio premio) {
        PremioDTO premioDTO = new PremioDTO(premio.getId());
        premioDTO.setTitulo(premio.getTitulo());

        return premioDTO;
    }
}

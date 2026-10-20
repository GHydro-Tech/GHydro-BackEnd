package com.ghydrobackend.ghydro.dto;

import com.ghydrobackend.ghydro.model.enums.StatusPlantio;

import java.time.LocalDate;

public record PlantioSafraDTO(
        Long id,
        Long setorId,
        String setorNome,
        Long culturaId,
        String culturaNome,
        LocalDate dataPlantio,
        LocalDate dataColheitaEstimada,
        StatusPlantio statusPlantio,
        LocalDate dataColheita) {
}

package com.ghydrobackend.ghydro.dto;

import java.time.LocalDate;

public record NovoPlantioDTO(Long culturaId, LocalDate dataPlantio, LocalDate dataColheitaEstimada) {
}

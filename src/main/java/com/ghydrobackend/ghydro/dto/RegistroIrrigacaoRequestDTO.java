
package com.ghydrobackend.ghydro.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RegistroIrrigacaoRequestDTO(

        @NotNull
        Long setorId,

        @NotNull
        LocalDateTime dataIrrigacao,

        @NotNull
        @Min(1)
        Integer duracaoMinutos

) {}

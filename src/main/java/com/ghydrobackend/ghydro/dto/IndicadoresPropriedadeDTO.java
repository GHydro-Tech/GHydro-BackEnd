package com.ghydrobackend.ghydro.dto;

import java.time.LocalDateTime;

public record IndicadoresPropriedadeDTO(
        Double bateriaMedia,
        Double umidade,
        LocalDateTime umidadeTimestamp
) {
}

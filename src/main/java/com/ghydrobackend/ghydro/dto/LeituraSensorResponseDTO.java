package com.ghydrobackend.ghydro.dto;

import java.time.LocalDateTime;
import com.ghydrobackend.ghydro.model.LeituraSensor;
import com.ghydrobackend.ghydro.model.enums.UnidadeMedida;


public record LeituraSensorResponseDTO(
        Long id,
        Long sensorId,
        LocalDateTime timestamp,
        double valorBruto,
        double valorTratado,
        UnidadeMedida unidadeMedida,
        double bateriaPorcentagem
) {
    public static LeituraSensorResponseDTO from(LeituraSensor leitura) {
        return new LeituraSensorResponseDTO(
                leitura.getId(),
                leitura.getSensor().getId(),
                leitura.getTimestamp(),
                leitura.getValorBruto(),
                leitura.getValorTratado(),
                leitura.getUnidadeMedida(),
                leitura.getBateria_porcentagem()
        );
    }
}

package com.ghydrobackend.ghydro.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RegistroIrrigacaoResponseDTO(
        Long id,
        Long setorId,
        String nomeSetor,
        Long dispositivoId,
        String nomeDispositivo,
        LocalDateTime dataIrrigacao,
        Integer duracaoMinutos,
        Double vazaoUtilizada,
        Double potenciaUtilizada,
        Double volumeAgua,
        Double consumoEnergia,
        BigDecimal tarifaAgua,
        BigDecimal tarifaEnergia,
        BigDecimal custoAgua,
        BigDecimal custoEnergia,
        BigDecimal custoTotal
) {}

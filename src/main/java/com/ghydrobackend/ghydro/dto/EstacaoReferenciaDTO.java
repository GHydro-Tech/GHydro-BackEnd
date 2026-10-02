package com.ghydrobackend.ghydro.dto;

import com.ghydrobackend.ghydro.model.enums.TipoEstacao;

public record EstacaoReferenciaDTO(
        Long id,
        String nome,
        TipoEstacao tipo,
        String latitude,
        String longitude) {
}

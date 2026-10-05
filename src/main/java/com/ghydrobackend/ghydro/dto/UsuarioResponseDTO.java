package com.ghydrobackend.ghydro.dto;

import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.model.enums.UserRole;

public record UsuarioResponseDTO(
    Long id,
    String email,
    UserRole role,
    Long funcionarioId,
    Long proprietarioId,
    String tipoVinculo
) {
    public UsuarioResponseDTO(Usuario u) {
        this(
            u.getId(),
            u.getEmail(),
            u.getRole(),
            u.getFuncionario() != null ? u.getFuncionario().getId() : null,
            u.getProprietario() != null ? u.getProprietario().getId() : null,
            u.getFuncionario() != null ? "FUNCIONARIO" : "PROPRIETARIO"
        );
    }
}
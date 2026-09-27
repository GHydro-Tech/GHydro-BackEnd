package com.ghydrobackend.ghydro.dto;

import com.ghydrobackend.ghydro.model.enums.UserRole;


public record UsuarioResponseDTO(
    Long id,
    String email,
    UserRole role,
    ProprietarioDTO proprietario
) {}
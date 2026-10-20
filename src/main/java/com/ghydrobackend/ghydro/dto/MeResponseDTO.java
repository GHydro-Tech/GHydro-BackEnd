package com.ghydrobackend.ghydro.dto;

import com.ghydrobackend.ghydro.model.enums.UserRole;

public record MeResponseDTO(Long id, String nome, String email, UserRole role, String cpf) {
}

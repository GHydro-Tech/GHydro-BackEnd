package com.ghydrobackend.ghydro.dto;

import com.ghydrobackend.ghydro.model.Proprietario;
import com.ghydrobackend.ghydro.model.enums.UserRole;

public record ProprietarioResponseDTO(
    Long id,
    String nome,
    String cpf,
    Long usuarioId,
    String email,
    UserRole role,
    int quantidadePropriedades
) {
    public ProprietarioResponseDTO(Proprietario p) {
        this(
            p.getId(),
            p.getNome(),
            p.getCpf(),
            p.getUsuario() != null ? p.getUsuario().getId() : null,
            p.getUsuario() != null ? p.getUsuario().getEmail() : null,
            p.getUsuario() != null ? p.getUsuario().getRole() : null,
            p.getPropriedades() != null ? p.getPropriedades().size() : 0
        );
    }
}
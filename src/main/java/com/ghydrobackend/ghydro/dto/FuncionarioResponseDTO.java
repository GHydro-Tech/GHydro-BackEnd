package com.ghydrobackend.ghydro.dto;

import java.time.LocalDate;

import com.ghydrobackend.ghydro.model.Funcionario;
import com.ghydrobackend.ghydro.model.enums.UserRole;

public record FuncionarioResponseDTO(
    Long id,
    String nomeFuncionario,
    String cpfFuncionario,
    LocalDate dataNascimentoFuncionario,
    String telefoneFuncionario,
    Long usuarioId,
    String email,
    UserRole role
) {
    public FuncionarioResponseDTO(Funcionario f) {
        this(
            f.getId(),
            f.getNomeFuncionario(),
            f.getCpfFuncionario(),
            f.getDataNascimentoFuncionario(),
            f.getTelefoneFuncionario(),
            f.getUsuario() != null ? f.getUsuario().getId() : null,
            f.getUsuario() != null ? f.getUsuario().getEmail() : null,
            f.getUsuario() != null ? f.getUsuario().getRole() : null
        );
    }
}

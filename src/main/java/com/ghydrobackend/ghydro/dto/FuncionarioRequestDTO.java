package com.ghydrobackend.ghydro.dto;

import java.time.LocalDate;

import com.ghydrobackend.ghydro.model.enums.UserRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record FuncionarioRequestDTO(
    @NotBlank(message = "O nome é obrigatório") 
    String nomeFuncionario,

    @NotBlank(message = "O CPF é obrigatório") 
    String cpfFuncionario,

    @NotNull(message = "A data de nascimento é obrigatória")
    LocalDate dataNascimentoFuncionario,

    String telefoneFuncionario,

    @NotNull(message = "A role de acesso é obrigatória") 
    UserRole role, // ADMIN ou TECNICO

    @NotBlank(message = "O e-mail é obrigatório") 
    @Email(message = "Formato de e-mail inválido") 
    String email,

    String senha // Obrigatória na criação, opcional na edição
) {}
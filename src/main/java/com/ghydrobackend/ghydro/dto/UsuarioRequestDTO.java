package com.ghydrobackend.ghydro.dto;

import com.ghydrobackend.ghydro.model.enums.UserRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioRequestDTO(
    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "Formato de e-mail inválido")
    String email,

    @NotBlank(message = "A senha é obrigatória.")
    @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres")
    String senha, // Obrigatória no cadastro direto, opcional no update

    @NotNull(message = "A role de acesso é obrigatória")
    UserRole role
) {}
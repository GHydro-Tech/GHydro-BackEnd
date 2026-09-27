package com.ghydrobackend.ghydro.dto;

import com.ghydrobackend.ghydro.model.enums.UserRole;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioCreateDTO(
    @NotBlank(message = "O e-mail é obrigatório.")
    @Email(message = "Forneça um e-mail válido.")
    String email,

    @NotBlank(message = "A senha é obrigatória.")
    @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres.")
    String senha,

    @NotNull(message = " O perfil de acesso (role) é obrigatório.")
    UserRole role,

    Long proprietarioId,

    @Valid
    ProprietarioDTO proprietario
) {}
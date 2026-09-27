package com.ghydrobackend.ghydro.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ProprietarioDTO(
    Long id,
    
    @NotBlank(message = "O nome do proprietário é obrigatório.")
    String nome,
    
    @NotBlank(message = "O CPF é obrigatório.")
    @Pattern(regexp = "^(?:\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}|\\d{11})$", message = "CPF em formato inválido.")
    String cpf
) {}
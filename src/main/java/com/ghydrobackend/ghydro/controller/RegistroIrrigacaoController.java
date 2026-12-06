
package com.ghydrobackend.ghydro.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ghydrobackend.ghydro.dto.RegistroIrrigacaoRequestDTO;
import com.ghydrobackend.ghydro.dto.RegistroIrrigacaoResponseDTO;
import com.ghydrobackend.ghydro.model.RegistroIrrigacao;
import com.ghydrobackend.ghydro.service.RegistroIrrigacaoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/registroIrrigacao")
@RequiredArgsConstructor 
public class RegistroIrrigacaoController {

    private final RegistroIrrigacaoService registroService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<RegistroIrrigacaoResponseDTO> registrar(
            @Valid @RequestBody RegistroIrrigacaoRequestDTO request) {

        RegistroIrrigacao registro = registroService.registrar(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(converterParaResponse(registro));
    }

    @GetMapping("/setor/{setorId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<RegistroIrrigacaoResponseDTO>> listarPorSetor(
            @PathVariable Long setorId) {

        List<RegistroIrrigacaoResponseDTO> registros = registroService
                .listarPorSetor(setorId)
                .stream()
                .map(this::converterParaResponse)
                .toList();

        return ResponseEntity.ok(registros);
    }

    @GetMapping("/propriedade/{propriedadeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<RegistroIrrigacaoResponseDTO>> listarPorPropriedade(
            @PathVariable Long propriedadeId) {

        List<RegistroIrrigacaoResponseDTO> registros = registroService
                .listarPorPropriedade(propriedadeId)
                .stream()
                .map(this::converterParaResponse)
                .toList();

        return ResponseEntity.ok(registros);
    }

    private RegistroIrrigacaoResponseDTO converterParaResponse(
            RegistroIrrigacao registro) {

        return new RegistroIrrigacaoResponseDTO(
                registro.getId(),
                registro.getSetor().getId(),
                registro.getSetor().getNome(),
                registro.getDispositivo().getId(),
                registro.getDispositivo().getNome(),
                registro.getDataIrrigacao(),
                registro.getDuracaoMinutos(),
                registro.getVazaoUtilizada(),
                registro.getPotenciaUtilizada(),
                registro.getVolumeAgua(),
                registro.getConsumoEnergia(),
                registro.getTarifaAgua(),
                registro.getTarifaEnergia(),
                registro.getCustoAgua(),
                registro.getCustoEnergia(),
                registro.getCustoTotal()
        );
    }
}

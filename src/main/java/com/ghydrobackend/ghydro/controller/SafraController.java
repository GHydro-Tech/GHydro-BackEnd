package com.ghydrobackend.ghydro.controller;

import com.ghydrobackend.ghydro.dto.NovaColheitaDTO;
import com.ghydrobackend.ghydro.dto.NovoPlantioDTO;
import com.ghydrobackend.ghydro.dto.PlantioSafraDTO;
import com.ghydrobackend.ghydro.dto.SetorSafraDTO;
import com.ghydrobackend.ghydro.service.SafraService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/propriedade/{propriedadeId}/safras")
public class SafraController {
    private final SafraService safraService;

    public SafraController(SafraService safraService) {
        this.safraService = safraService;
    }

    @GetMapping("/setores")
    public List<SetorSafraDTO> listarSetores(@PathVariable Long propriedadeId) {
        return safraService.listarSetores(propriedadeId);
    }

    @GetMapping("/setores/{setorId}/historico")
    public List<PlantioSafraDTO> listarHistorico(@PathVariable Long propriedadeId, @PathVariable Long setorId) {
        return safraService.listarHistorico(propriedadeId, setorId);
    }

    @PostMapping("/setores/{setorId}/plantios")
    @ResponseStatus(HttpStatus.CREATED)
    public PlantioSafraDTO iniciarPlantio(@PathVariable Long propriedadeId, @PathVariable Long setorId,
                                          @RequestBody NovoPlantioDTO pedido) {
        return safraService.iniciarPlantio(propriedadeId, setorId, pedido);
    }

    @PostMapping("/setores/{setorId}/plantios/{plantioId}/colheita")
    @ResponseStatus(HttpStatus.CREATED)
    public PlantioSafraDTO registrarColheita(@PathVariable Long propriedadeId, @PathVariable Long setorId,
                                             @PathVariable Long plantioId,
                                             @RequestBody NovaColheitaDTO pedido) {
        return safraService.registrarColheita(propriedadeId, setorId, plantioId, pedido);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public org.springframework.http.ResponseEntity<Map<String, String>> erro(ResponseStatusException exception) {
        return org.springframework.http.ResponseEntity.status(exception.getStatusCode())
                .body(Map.of("message", exception.getReason() == null ? "Operação inválida." : exception.getReason()));
    }
}

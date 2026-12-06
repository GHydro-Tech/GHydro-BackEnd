
package com.ghydrobackend.ghydro.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ghydrobackend.ghydro.dto.RecomendacaoIrrigacaoDTO;
import com.ghydrobackend.ghydro.service.RecomendacaoIrrigacaoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/recomendacoes-irrigacao")
@RequiredArgsConstructor 
public class RecomendacaoIrrigacaoController {

    private final RecomendacaoIrrigacaoService recomendacaoIrrigacaoService;

    // Lista as análises de todos os setores de uma propriedade
    @GetMapping("/propriedade/{propriedadeId}")
    public List<RecomendacaoIrrigacaoDTO> listarPorPropriedade(
            @PathVariable Long propriedadeId) {

        return recomendacaoIrrigacaoService
                .listarPorPropriedade(propriedadeId);
    }
}

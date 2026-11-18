
package com.ghydrobackend.ghydro.controller;

import com.ghydrobackend.ghydro.dto.RecomendacaoIrrigacaoDTO;
import com.ghydrobackend.ghydro.service.RecomendacaoIrrigacaoService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/recomendacoes-irrigacao")
public class RecomendacaoIrrigacaoController {

    @Autowired
    private RecomendacaoIrrigacaoService recomendacaoIrrigacaoService;

    // Lista as análises de todos os setores de uma propriedade
    @GetMapping("/propriedade/{propriedadeId}")
    public List<RecomendacaoIrrigacaoDTO> listarPorPropriedade(
            @PathVariable Long propriedadeId) {

        return recomendacaoIrrigacaoService
                .listarPorPropriedade(propriedadeId);
    }
}

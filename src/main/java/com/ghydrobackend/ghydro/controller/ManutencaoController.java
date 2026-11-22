package com.ghydrobackend.ghydro.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ghydrobackend.ghydro.model.Manutencao;
import com.ghydrobackend.ghydro.model.enums.TipoManutencao;
import com.ghydrobackend.ghydro.service.ManutencaoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("manutencao") // URL isolada para indicar que é área administrativa
@CrossOrigin("*")
@PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')") // Tranca TODAS as rotas desta classe!
@RequiredArgsConstructor 
public class ManutencaoController {

    private final ManutencaoService manutencaoService;

    @PostMapping
    public Manutencao salvarManutencao(@RequestBody Manutencao manutencao) {
        return manutencaoService.salvarManutencao(manutencao);
    }

    @GetMapping
    public List<Manutencao> listarManutencoes() {
        return manutencaoService.listarManutencoes();
    }

    // Rota para ver o histórico de uma peça só: GET /admin/manutencao/equipamento/SENSOR/5
    @GetMapping("/equipamento/{tipo}/{id}")
    public List<Manutencao> buscarPorEquipamento(@PathVariable String tipo, @PathVariable Long id) {
        return manutencaoService.buscarPorEquipamento(id, tipo);
    }

    @GetMapping("/tipos")
    public List<TipoManutencao> listarTiposManutencao() {
        return manutencaoService.listarTiposManutencao();
    }

    @PutMapping("/{id}")
    public Manutencao atualizarManutencao(@PathVariable Long id, @RequestBody Manutencao manutencao) {
        return manutencaoService.atualizarManutencao(id, manutencao);
    }

    @DeleteMapping("/{id}")
    public void deletarManutencao(@PathVariable Long id) {
        manutencaoService.deletarManutencao(id);
    }

    @GetMapping("/equipamento/{id}")
    public List<Manutencao> listarPorEquipamento(
            @PathVariable Long id,
            @RequestParam String tipoEquipamento) {

        return manutencaoService.listarPorEquipamento(
                id,
                tipoEquipamento
        );
    }
}
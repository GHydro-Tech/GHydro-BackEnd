package com.ghydrobackend.ghydro.controller;

import com.ghydrobackend.ghydro.dto.IndicadoresPropriedadeDTO;
import com.ghydrobackend.ghydro.dto.EstacaoReferenciaDTO;
import com.ghydrobackend.ghydro.model.Propriedade;
import com.ghydrobackend.ghydro.service.PropriedadeService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("propriedade")
public class PropriedadeController {

    @Autowired
    private PropriedadeService propriedadeService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public Propriedade salvarPropriedade(@RequestBody Propriedade propriedade){
        return propriedadeService.salvarPropriedade(propriedade);
    }

    @GetMapping
    public List<Propriedade> listarPropriedade(){
        return propriedadeService.listarPropriedade();
    }

    @GetMapping("/{id}/indicadores")
    public IndicadoresPropriedadeDTO buscarIndicadores(@PathVariable Long id) {
        return propriedadeService.buscarIndicadores(id);
    }

    @GetMapping("/{id}/estacoes")
    public List<EstacaoReferenciaDTO> buscarEstacoes(@PathVariable Long id) {
        return propriedadeService.buscarEstacoes(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public Propriedade atualizarPropriedade(@PathVariable Long id, @RequestBody Propriedade propriedade) {
        // Agora passamos o ID da URL e o Objeto do Body para a Service
        return propriedadeService.atualizarPropriedade(id, propriedade);
    }

    @DeleteMapping("/{id}/")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public void deletarPropriedade(@PathVariable Long id){
        propriedadeService.deletarPropriedade(id);
    }
    
}

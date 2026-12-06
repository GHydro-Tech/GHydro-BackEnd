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
import org.springframework.web.bind.annotation.RestController;

import com.ghydrobackend.ghydro.model.TipoSolo;
import com.ghydrobackend.ghydro.service.TipoSoloService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("tipoSolo")
@CrossOrigin("*")
@RequiredArgsConstructor 
public class TipoSoloController {

    private final TipoSoloService tipoSoloService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO')")
    public TipoSolo salvarTipoSolo(@RequestBody TipoSolo tipoSolo){
        return tipoSoloService.salvarTipoSolo(tipoSolo);
    }

    @GetMapping
    public List<TipoSolo> listarTipoSolo(){
        return tipoSoloService.listarTipoSolo();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO')")
    public TipoSolo atualizarCultura(@PathVariable Long id, @RequestBody TipoSolo tipoSolo) {
        // Agora passamos o ID da URL e o Objeto do Body para a Service
        return tipoSoloService.atualizarTipoSolo(id, tipoSolo);
    }

    @DeleteMapping("/{id}/")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO')")
    public void deletarTipoSolo(@PathVariable Long id){
        tipoSoloService.deletarTipoSolo(id);
    }
    
}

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

import com.ghydrobackend.ghydro.model.EstadoFenologico;
import com.ghydrobackend.ghydro.service.EstadoFenologicoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("estadoFenologico")
@CrossOrigin("*")
@RequiredArgsConstructor 
public class EstadoFenologicoController {

    private final EstadoFenologicoService estadoFenologicoService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public EstadoFenologico salvarEstadoFenologico(@RequestBody EstadoFenologico estadoFenologico){
        return estadoFenologicoService.salvarEstadoFenologico(estadoFenologico);
    }

    @GetMapping
    public List<EstadoFenologico> listarEstadoFenologico(){
        return estadoFenologicoService.listarEstadoFenologico();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public EstadoFenologico atualizarEstadoFenologico(@PathVariable Long id, @RequestBody EstadoFenologico estadoFenologico) {
        // Agora passamos o ID da URL e o Objeto do Body para a Service
        return estadoFenologicoService.atualizarEstadoFenologico(id, estadoFenologico);
    }


    @DeleteMapping("/{id}/")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public void deletarEstadoFenologico(@PathVariable Long id){
        estadoFenologicoService.deletarEstadoFenologico(id);
    }
    
}

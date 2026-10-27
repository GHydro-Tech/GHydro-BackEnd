
package com.ghydrobackend.ghydro.controller;

import com.ghydrobackend.ghydro.model.Plantio;
import com.ghydrobackend.ghydro.service.PlantioService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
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

@RestController
@RequestMapping("/plantio")
@CrossOrigin("*")
public class PlantioController {

    @Autowired
    private PlantioService plantioService;

    // CADASTRAR PLANTIO
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO', 'PRODUTOR')")
    public Plantio salvarPlantio(@RequestBody Plantio plantio) {

        return plantioService.salvarPlantio(plantio);
    }

    // LISTAR PLANTIOS DE PROPRIEDADES ATIVAS
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<Plantio> listarPlantio() {

        return plantioService.listarPlantio();
    }

    // ATUALIZAR PLANTIO
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO', 'PRODUTOR')")
    public Plantio atualizarPlantio(
            @PathVariable Long id,
            @RequestBody Plantio plantio) {

        return plantioService.atualizarPlantio(id, plantio);
    }

    // EXCLUIR PLANTIO
    @DeleteMapping({"/{id}", "/{id}/"})
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public ResponseEntity<Void> deletarPlantio(
            @PathVariable Long id) {

        plantioService.deletarPlantio(id);

        return ResponseEntity.noContent().build();
    }
}

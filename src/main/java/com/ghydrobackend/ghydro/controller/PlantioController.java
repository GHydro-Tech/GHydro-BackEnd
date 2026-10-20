package com.ghydrobackend.ghydro.controller;

import com.ghydrobackend.ghydro.model.Plantio;
import com.ghydrobackend.ghydro.service.PlantioService;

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
@RequestMapping("plantio")
public class PlantioController {

    @Autowired
    private PlantioService plantioService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public Plantio salvarPlantio(@RequestBody Plantio plantio){
        return plantioService.salvarPlantio(plantio);
    }

    @GetMapping
    public List<Plantio> listarPlantio(){
        return plantioService.listarPlantio();
    }

    @GetMapping("/{id}")
    public Plantio buscarPorId(@PathVariable Long id) {
        return plantioService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public Plantio atualizarPlantio(@PathVariable Long id, @RequestBody Plantio plantio) {
        // Agora passamos o ID da URL e o Objeto do Body para a Service
        return plantioService.atualizarPlantio(id, plantio);
    }

    @DeleteMapping("/{id}/")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public void deletarPlantio(@PathVariable Long id){
        plantioService.deletarPlantio(id);
    }
    
}

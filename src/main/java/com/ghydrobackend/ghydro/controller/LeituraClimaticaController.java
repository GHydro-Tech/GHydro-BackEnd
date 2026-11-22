package com.ghydrobackend.ghydro.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ghydrobackend.ghydro.model.LeituraClimatica;
import com.ghydrobackend.ghydro.service.LeituraClimaticaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("leituraClimatica")
@CrossOrigin("*")
@RequiredArgsConstructor 
public class LeituraClimaticaController {

    private final LeituraClimaticaService leituraClimaticaService;

    @PostMapping
    public LeituraClimatica salvarLeituraClimatica(@RequestBody LeituraClimatica leituraClimatica){
        return leituraClimaticaService.salvarLeituraClimatica(leituraClimatica);
    }

    @GetMapping
    public List<LeituraClimatica> listarLeituraClimatica(){
        return leituraClimaticaService.listarLeituraClimatica();
    }

    @PutMapping("/{id}")
    public LeituraClimatica atualizarLeituraClimatica(@PathVariable Long id, @RequestBody LeituraClimatica leituraClimatica) {
        // Agora passamos o ID da URL e o Objeto do Body para a Service
        return leituraClimaticaService.atualizarLeituraClimatica(id, leituraClimatica);
    }

    @DeleteMapping("/{id}/")
    public void deletarLeituraClimatica(@PathVariable Long id){
        leituraClimaticaService.deletarLeituraClimatica(id);
    }
    
}

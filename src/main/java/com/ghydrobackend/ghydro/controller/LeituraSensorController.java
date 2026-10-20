package com.ghydrobackend.ghydro.controller;

import com.ghydrobackend.ghydro.model.LeituraSensor;
import com.ghydrobackend.ghydro.service.LeituraSensorService;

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
@RequestMapping("leituraSensor")
public class LeituraSensorController {

    @Autowired
    private LeituraSensorService leituraSensorService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public LeituraSensor salvarLeituraSensor(@RequestBody LeituraSensor leituraSensor){
        return leituraSensorService.salvarLeituraSensor(leituraSensor);
    }

    @GetMapping
    public List<LeituraSensor> listarLeituraSensor(){
        return leituraSensorService.listarLeituraSensor();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public LeituraSensor atualizarLeituraSensor(@PathVariable Long id, @RequestBody LeituraSensor leituraSensor) {
        // Agora passamos o ID da URL e o Objeto do Body para a Service
        return leituraSensorService.atualizarLeituraSensor(id, leituraSensor);
    }

    @DeleteMapping("/{id}/")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public void deletarLeituraSensor(@PathVariable Long id){
        leituraSensorService.deletarLeituraSensor(id);
    }
    
}

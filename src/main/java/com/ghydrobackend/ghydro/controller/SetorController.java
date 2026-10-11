package com.ghydrobackend.ghydro.controller;


import com.ghydrobackend.ghydro.model.Setor;
import com.ghydrobackend.ghydro.service.SetorService;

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
@RequestMapping("setor")
@CrossOrigin("*")
public class SetorController {

    @Autowired
    private SetorService setorService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO')")
    public Setor salvarSetor(@RequestBody Setor setor){
        return setorService.salvarSetor(setor);
    }

    @GetMapping
    public List<Setor> listarSetor(){
        return setorService.listarSetor();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO')")
    public Setor atualizarSetor(@PathVariable Long id, @RequestBody Setor setor) {
        // Agora passamos o ID da URL e o Objeto do Body para a Service
        return setorService.atualizarSetor(id, setor);
    }

    @DeleteMapping("/{id}/")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO')")
    public void deletarSetor(@PathVariable Long id){
        setorService.deletarSetor(id);
    }

    @GetMapping("/propriedade/{propriedadeId}")
    public ResponseEntity<List<Setor>> listarPorPropriedade(
            @PathVariable Long propriedadeId) {

        List<Setor> setores =
                setorService.listarPorPropriedade(propriedadeId);

        return ResponseEntity.ok(setores);
    }
    
}

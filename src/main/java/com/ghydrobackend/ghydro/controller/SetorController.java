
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
@RequestMapping("/setor")
@CrossOrigin("*")
public class SetorController {

    @Autowired
    private SetorService setorService;

    // CADASTRAR
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO')")
    public Setor salvarSetor(@RequestBody Setor setor) {
        return setorService.salvarSetor(setor);
    }

    // LISTAR SOMENTE SETORES DE PROPRIEDADES ATIVAS
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<Setor> listarSetor() {
        return setorService.listarSetor();
    }

    // ATUALIZAR
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO')")
    public Setor atualizarSetor(
            @PathVariable Long id,
            @RequestBody Setor setor) {

        return setorService.atualizarSetor(id, setor);
    }

    // EXCLUIR
    @DeleteMapping({"/{id}", "/{id}/"})
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO')")
    public ResponseEntity<Void> deletarSetor(@PathVariable Long id) {

        setorService.deletarSetor(id);

        return ResponseEntity.noContent().build();
    }

    // LISTAR POR PROPRIEDADE
    @GetMapping("/propriedade/{propriedadeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Setor>> listarPorPropriedade(
            @PathVariable Long propriedadeId) {

        List<Setor> setores =
                setorService.listarPorPropriedade(propriedadeId);

        return ResponseEntity.ok(setores);
    }
}

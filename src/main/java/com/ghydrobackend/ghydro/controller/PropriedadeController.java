
package com.ghydrobackend.ghydro.controller;

import com.ghydrobackend.ghydro.dto.EstacaoReferenciaDTO;
import com.ghydrobackend.ghydro.model.Propriedade;
import com.ghydrobackend.ghydro.service.PropriedadeService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/propriedade")
@CrossOrigin("*")
public class PropriedadeController {

    @Autowired
    private PropriedadeService propriedadeService;

    // ==========================================
    // CADASTRAR PROPRIEDADE
    // ==========================================

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public Propriedade salvarPropriedade(
            @RequestBody Propriedade propriedade) {

        return propriedadeService.salvarPropriedade(propriedade);
    }

    // ==========================================
    // LISTAR PROPRIEDADES ATIVAS
    // ==========================================

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<Propriedade> listarPropriedade() {

        return propriedadeService.listarPropriedade();
    }

    // ==========================================
    // BUSCAR PROPRIEDADE POR ID
    // ==========================================

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Propriedade buscarPorId(@PathVariable Long id) {

        return propriedadeService.buscarPorId(id);
    }

    // ==========================================
    // ATUALIZAR PROPRIEDADE
    // ==========================================

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public Propriedade atualizarPropriedade(
            @PathVariable Long id,
            @RequestBody Propriedade propriedade) {

        return propriedadeService.atualizarPropriedade(
                id,
                propriedade
        );
    }

    // ==========================================
    // DESATIVAR PROPRIEDADE
    // ==========================================

    @PatchMapping("/{id}/desativar")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public ResponseEntity<Void> desativarPropriedade(
            @PathVariable Long id) {

        propriedadeService.desativarPropriedade(id);

        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // REATIVAR PROPRIEDADE
    // ==========================================

    @PatchMapping("/{id}/reativar")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public ResponseEntity<Void> reativarPropriedade(
            @PathVariable Long id) {

        propriedadeService.reativarPropriedade(id);

        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // EXCLUIR DEFINITIVAMENTE
    // ==========================================

    @DeleteMapping({"/{id}", "/{id}/"})
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public ResponseEntity<Void> deletarPropriedade(
            @PathVariable Long id) {

        propriedadeService.deletarPropriedade(id);

        return ResponseEntity.noContent().build();
    }


    @GetMapping("/desativadas")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public List<Propriedade> listarDesativadas() {
        return propriedadeService.listarPropriedadesDesativadas();
    }

}

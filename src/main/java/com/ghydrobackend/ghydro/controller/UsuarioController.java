package com.ghydrobackend.ghydro.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ghydrobackend.ghydro.dto.UsuarioAtualizarSenhaDTO;
import com.ghydrobackend.ghydro.dto.UsuarioResponseDTO;
import com.ghydrobackend.ghydro.service.UsuarioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/usuario")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodos() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    @PutMapping("/{id}/email")
    public ResponseEntity<UsuarioResponseDTO> atualizarEmail(@PathVariable Long id, @RequestParam String email) {
        return ResponseEntity.ok(usuarioService.atualizarEmail(id, email));
    }

    @PutMapping("/{id}/senha")
    public ResponseEntity atualizarSenha(@PathVariable Long id, @Valid @RequestBody UsuarioAtualizarSenhaDTO dto) {
    usuarioService.atualizarSenha(id, dto);
    return ResponseEntity.noContent().build();
    }

}
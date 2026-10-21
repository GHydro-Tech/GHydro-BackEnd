package com.ghydrobackend.ghydro.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ghydrobackend.ghydro.dto.ProprietarioRequestDTO;
import com.ghydrobackend.ghydro.dto.ProprietarioResponseDTO;
import com.ghydrobackend.ghydro.service.ProprietarioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("proprietario")
@CrossOrigin("*")
public class ProprietarioController {

    private final ProprietarioService proprietarioService;

    public ProprietarioController(ProprietarioService proprietarioService) {
        this.proprietarioService = proprietarioService;
    }

    @GetMapping
    public ResponseEntity<List<ProprietarioResponseDTO>> listarTodos() {
        return ResponseEntity.ok(proprietarioService.listarProprietarios());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProprietarioResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(proprietarioService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<ProprietarioResponseDTO> criar(@Valid @RequestBody ProprietarioRequestDTO dto) {
        ProprietarioResponseDTO criado = proprietarioService.salvarProprietario(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProprietarioResponseDTO> atualizar(@PathVariable Long id, @Valid @RequestBody ProprietarioRequestDTO dto) {
        ProprietarioResponseDTO atualizado = proprietarioService.atualizarProprietario(id, dto);
        return ResponseEntity.ok(atualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        proprietarioService.deletarProprietario(id);
        return ResponseEntity.noContent().build();
    }
}

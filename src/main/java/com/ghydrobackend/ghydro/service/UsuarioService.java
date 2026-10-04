package com.ghydrobackend.ghydro.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ghydrobackend.ghydro.dto.UsuarioResponseDTO;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.repository.UsuarioRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioResponseDTO::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorId(Long id) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado com o ID: " + id));
        return new UsuarioResponseDTO(u);
    }

    @Transactional
    public UsuarioResponseDTO atualizarEmail(Long id, String novoEmail) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado com o ID: " + id));

        if (!usuario.getEmail().equalsIgnoreCase(novoEmail) && usuarioRepository.existsByEmail(novoEmail)) {
            throw new IllegalArgumentException("Este e-mail já está em uso por outro usuário.");
        }

        usuario.setEmail(novoEmail);
        return new UsuarioResponseDTO(usuarioRepository.save(usuario));
    }

}
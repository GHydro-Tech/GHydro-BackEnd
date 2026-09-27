package com.ghydrobackend.ghydro.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ghydrobackend.ghydro.dto.ProprietarioDTO;
import com.ghydrobackend.ghydro.dto.UsuarioCreateDTO;
import com.ghydrobackend.ghydro.dto.UsuarioResponseDTO;
import com.ghydrobackend.ghydro.model.Proprietario;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.model.enums.UserRole;
import com.ghydrobackend.ghydro.repository.ProprietarioRepository;
import com.ghydrobackend.ghydro.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ProprietarioRepository proprietarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioResponseDTO criar(UsuarioCreateDTO dto) {
        if (usuarioRepository.existsByEmail(dto.email())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "E-mail já cadastrado no sistema.");
        }

        Usuario usuario = new Usuario();
        usuario.setEmail(dto.email());
        usuario.setSenha(passwordEncoder.encode(dto.senha()));
        usuario.setRole(dto.role());

        processarVinculoProprietario(usuario, dto);

        Usuario usuarioSalvo = usuarioRepository.save(usuario);
        return toResponseDTO(usuarioSalvo);
    }

    @Transactional(readOnly = true)
    public List listarTodos() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
        return toResponseDTO(usuario);
    }

    @Transactional
    public UsuarioResponseDTO atualizar(Long id, UsuarioCreateDTO dto) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));

        // Valida se o email alterado já pertence a outro usuário
        if (!usuario.getEmail().equals(dto.email()) && usuarioRepository.existsByEmail(dto.email())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "E-mail já cadastrado no sistema.");
        }

        usuario.setEmail(dto.email());
        if (dto.senha() != null && !dto.senha().isBlank()) {
            usuario.setSenha(passwordEncoder.encode(dto.senha()));
        }
        usuario.setRole(dto.role());

        processarVinculoProprietario(usuario, dto);

        Usuario usuarioAtualizado = usuarioRepository.save(usuario);
        return toResponseDTO(usuarioAtualizado);
    }

    @Transactional
    public void deletar(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado.");
        }
        usuarioRepository.deleteById(id);
    }

    private void processarVinculoProprietario(Usuario usuario, UsuarioCreateDTO dto) {
        if (dto.role() == UserRole.PRODUTOR) {
            if (dto.proprietario() != null) {
                if (usuario.getProprietario() == null && proprietarioRepository.existsByCpf(dto.proprietario().cpf())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CPF já cadastrado para outro proprietário.");
                }
                Proprietario proprietario = usuario.getProprietario() != null ? usuario.getProprietario() : new Proprietario();
                proprietario.setNome(dto.proprietario().nome());
                proprietario.setCpf(dto.proprietario().cpf());
                usuario.setProprietario(proprietario);

            } else if (dto.proprietarioId() != null) {
                Proprietario proprietarioExistente = proprietarioRepository.findById(dto.proprietarioId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Proprietário informado não existe."));
                usuario.setProprietario(proprietarioExistente);

            } else {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dados do proprietário são obrigatórios para o perfil PRODUTOR.");
            }
        } else {
            usuario.setProprietario(null);
        }
    }

    private UsuarioResponseDTO toResponseDTO(Usuario entity) {
        ProprietarioDTO propDTO = null;
        if (entity.getProprietario() != null) {
            propDTO = new ProprietarioDTO(
                entity.getProprietario().getId(),
                entity.getProprietario().getNome(),
                entity.getProprietario().getCpf()
            );
        }
        return new UsuarioResponseDTO(entity.getId(), entity.getEmail(), entity.getRole(), propDTO);
    }
}
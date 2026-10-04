package com.ghydrobackend.ghydro.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ghydrobackend.ghydro.dto.ProprietarioRequestDTO;
import com.ghydrobackend.ghydro.dto.ProprietarioResponseDTO;
import com.ghydrobackend.ghydro.model.Proprietario;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.model.enums.UserRole;
import com.ghydrobackend.ghydro.repository.ProprietarioRepository;
import com.ghydrobackend.ghydro.repository.UsuarioRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class ProprietarioService {

    private final ProprietarioRepository proprietarioRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public ProprietarioService(ProprietarioRepository proprietarioRepository,
                               UsuarioRepository usuarioRepository,
                               PasswordEncoder passwordEncoder) {
        this.proprietarioRepository = proprietarioRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List listarProprietarios() {
        return proprietarioRepository.findAll().stream()
                .map(ProprietarioResponseDTO::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProprietarioResponseDTO buscarPorId(Long id) {
        Proprietario p = proprietarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Proprietário não encontrado com o ID: " + id));
        return new ProprietarioResponseDTO(p);
    }

    @Transactional
    public ProprietarioResponseDTO salvarProprietario(ProprietarioRequestDTO dto) {
        String cpfLimpo = limparCpf(dto.cpf());

        // 1. Validações de duplicidade
        if (proprietarioRepository.existsByCpf(cpfLimpo)) {
            throw new IllegalArgumentException("Já existe um proprietário cadastrado com este CPF.");
        }

        if (usuarioRepository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("Este e-mail já está em uso por outro usuário.");
        }

        if (dto.senha() == null || dto.senha().isBlank()) {
            throw new IllegalArgumentException("A senha é obrigatória para a criação da conta.");
        }

        // 2. Instancia a conta de acesso (Usuario) - Role fixa para Proprietários
        Usuario usuario = new Usuario();
        usuario.setEmail(dto.email());
        usuario.setSenha(passwordEncoder.encode(dto.senha()));
        usuario.setRole(UserRole.PRODUTOR);

        // 3. Instancia o perfil do Proprietario
        Proprietario proprietario = new Proprietario();
        proprietario.setNome(dto.nome());
        proprietario.setCpf(cpfLimpo);
        proprietario.setUsuario(usuario);

        Proprietario salvo = proprietarioRepository.save(proprietario);
        return new ProprietarioResponseDTO(salvo);
    }

    @Transactional
    public ProprietarioResponseDTO atualizarProprietario(Long id, ProprietarioRequestDTO dto) {
        Proprietario proprietarioExistente = proprietarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Proprietário não encontrado com o ID: " + id));

        String cpfLimpo = limparCpf(dto.cpf());

        // Se alterou o CPF, valida se o novo CPF pertence a outro proprietário
        if (!proprietarioExistente.getCpf().equals(cpfLimpo) && 
            proprietarioRepository.existsByCpf(cpfLimpo)) {
            throw new IllegalArgumentException("Já existe outro proprietário cadastrado com este CPF.");
        }

        // 1. Atualiza dados cadastrais
        proprietarioExistente.setNome(dto.nome());
        proprietarioExistente.setCpf(cpfLimpo);

        // 2. Atualiza conta de usuário associada
        Usuario usuario = proprietarioExistente.getUsuario();
        if (usuario != null) {
            // Se alterou o e-mail, valida se o novo já existe no banco
            if (!usuario.getEmail().equalsIgnoreCase(dto.email()) && usuarioRepository.existsByEmail(dto.email())) {
                throw new IllegalArgumentException("Este e-mail já está em uso por outro usuário.");
            }

            usuario.setEmail(dto.email());

            // Atualiza a senha apenas se informada no DTO
            if (dto.senha() != null && !dto.senha().isBlank()) {
                usuario.setSenha(passwordEncoder.encode(dto.senha()));
            }
        }

        Proprietario atualizado = proprietarioRepository.save(proprietarioExistente);
        return new ProprietarioResponseDTO(atualizado);
    }

    @Transactional
    public void deletarProprietario(Long id) {
        if (!proprietarioRepository.existsById(id)) {
            throw new EntityNotFoundException("Proprietário não encontrado para exclusão.");
        }
        proprietarioRepository.deleteById(id);
    }

    private String limparCpf(String cpf) {
        if (cpf == null) return null;
        return cpf.replaceAll("\\D", "");
    }
}
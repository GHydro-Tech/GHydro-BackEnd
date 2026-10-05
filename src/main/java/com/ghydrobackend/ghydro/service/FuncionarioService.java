package com.ghydrobackend.ghydro.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ghydrobackend.ghydro.dto.FuncionarioRequestDTO;
import com.ghydrobackend.ghydro.dto.FuncionarioResponseDTO;
import com.ghydrobackend.ghydro.model.Funcionario;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.repository.FuncionarioRepository;
import com.ghydrobackend.ghydro.repository.UsuarioRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class FuncionarioService {

    private final FuncionarioRepository funcionarioRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public FuncionarioService(FuncionarioRepository funcionarioRepository,
                              UsuarioRepository usuarioRepository,
                              PasswordEncoder passwordEncoder) {
        this.funcionarioRepository = funcionarioRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List listarFuncionarios() {
        return funcionarioRepository.findAll().stream()
                .map(FuncionarioResponseDTO::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public FuncionarioResponseDTO buscarPorId(Long id) {
        Funcionario f = funcionarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Funcionário não encontrado com o ID: " + id));
        return new FuncionarioResponseDTO(f);
    }

    @Transactional
    public FuncionarioResponseDTO salvarFuncionario(FuncionarioRequestDTO dto) {
        String cpfLimpo = limparCpf(dto.cpfFuncionario());

        if (funcionarioRepository.existsByCpfFuncionario(cpfLimpo)) {
            throw new IllegalArgumentException("Já existe um funcionário cadastrado com este CPF.");
        }

        if (usuarioRepository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("Este e-mail já está em uso por outro usuário.");
        }

        if (dto.senha() == null || dto.senha().isBlank()) {
            throw new IllegalArgumentException("A senha é obrigatória para a criação da conta.");
        }

        // 1. Instancia a conta de acesso (Usuario)
        Usuario usuario = new Usuario();
        usuario.setEmail(dto.email());
        usuario.setSenha(passwordEncoder.encode(dto.senha()));
        usuario.setRole(dto.role());

        // 2. Instancia o perfil do Funcionario
        Funcionario funcionario = new Funcionario();
        funcionario.setNomeFuncionario(dto.nomeFuncionario());
        funcionario.setDataNascimentoFuncionario(dto.dataNascimentoFuncionario());
        funcionario.setCpfFuncionario(cpfLimpo);
        funcionario.setTelefoneFuncionario(dto.telefoneFuncionario());
        funcionario.setUsuario(usuario);

        Funcionario salvo = funcionarioRepository.save(funcionario);
        return new FuncionarioResponseDTO(salvo);
    }

    @Transactional
    public FuncionarioResponseDTO atualizarFuncionario(Long id, FuncionarioRequestDTO dto) {
        Funcionario funcionarioExistente = funcionarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Funcionário não encontrado com o ID: " + id));

        String cpfLimpo = limparCpf(dto.cpfFuncionario());

        if (!funcionarioExistente.getCpfFuncionario().equals(cpfLimpo) && 
            funcionarioRepository.existsByCpfFuncionario(cpfLimpo)) {
            throw new IllegalArgumentException("Já existe outro funcionário cadastrado com este CPF.");
        }

        // 1. Atualiza dados do Funcionario
        funcionarioExistente.setNomeFuncionario(dto.nomeFuncionario());
        funcionarioExistente.setDataNascimentoFuncionario(dto.dataNascimentoFuncionario());
        funcionarioExistente.setCpfFuncionario(cpfLimpo);
        funcionarioExistente.setTelefoneFuncionario(dto.telefoneFuncionario());

        // 2. Atualiza dados do Usuario associado
        Usuario usuario = funcionarioExistente.getUsuario();
        if (usuario != null) {
            if (!usuario.getEmail().equalsIgnoreCase(dto.email()) && usuarioRepository.existsByEmail(dto.email())) {
                throw new IllegalArgumentException("Este e-mail já está em uso por outro usuário.");
            }

            usuario.setEmail(dto.email());
            usuario.setRole(dto.role());

            if (dto.senha() != null && !dto.senha().isBlank()) {
                usuario.setSenha(passwordEncoder.encode(dto.senha()));
            }
        }

        Funcionario atualizado = funcionarioRepository.save(funcionarioExistente);
        return new FuncionarioResponseDTO(atualizado);
    }

    @Transactional
    public void deletarFuncionario(Long id) {
        if (!funcionarioRepository.existsById(id)) {
            throw new EntityNotFoundException("Funcionário não encontrado para exclusão.");
        }
        funcionarioRepository.deleteById(id);
    }

    private String limparCpf(String cpf) {
        if (cpf == null) return null;
        return cpf.replaceAll("\\D", "");
    }
}
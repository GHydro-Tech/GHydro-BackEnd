package com.ghydrobackend.ghydro.service;

import com.ghydrobackend.ghydro.dto.ProprietarioDTO;
import com.ghydrobackend.ghydro.dto.UsuarioCreateDTO;
import com.ghydrobackend.ghydro.dto.UsuarioResponseDTO;
import com.ghydrobackend.ghydro.model.Proprietario;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.model.enums.UserRole;
import com.ghydrobackend.ghydro.repository.ProprietarioRepository;
import com.ghydrobackend.ghydro.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ProprietarioRepository proprietarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioResponseDTO criar(UsuarioCreateDTO dto) {
        // 1. Validação de Unicidade do E-mail
        if (usuarioRepository.existsByEmail(dto.email())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "E-mail já cadastrado no sistema.");
        }

        Usuario usuario = new Usuario();
        usuario.setEmail(dto.email());
        usuario.setSenha(passwordEncoder.encode(dto.senha()));
        usuario.setRole(dto.role());

        // 2. Regra de Negócio Condicional para PRODUTOR
        if (dto.role() == UserRole.PRODUTOR) {
            if (dto.proprietario() != null) {
                if (proprietarioRepository.existsByCpf(dto.proprietario().cpf())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CPF já cadastrado para outro proprietário.");
                }
                Proprietario novoProprietario = new Proprietario();
                novoProprietario.setNome(dto.proprietario().nome());
                novoProprietario.setCpf(dto.proprietario().cpf());
                usuario.setProprietario(novoProprietario);

            } else if (dto.proprietarioId() != null) {
                Proprietario proprietarioExistente = proprietarioRepository.findById(dto.proprietarioId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Proprietário informado não existe."));
                usuario.setProprietario(proprietarioExistente);

            } else {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dados do proprietário são obrigatórios para o perfil PRODUTOR.");
            }
        }

        Usuario usuarioSalvo = usuarioRepository.save(usuario);
        return toResponseDTO(usuarioSalvo);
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
package com.ghydrobackend.ghydro.security;

import com.ghydrobackend.ghydro.model.Propriedade;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.model.enums.UserRole;
import com.ghydrobackend.ghydro.repository.ProprietarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class FarmAccessService {
    private final ProprietarioRepository proprietarioRepository;

    public FarmAccessService(ProprietarioRepository proprietarioRepository) {
        this.proprietarioRepository = proprietarioRepository;
    }

    public Usuario currentUser() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Usuario usuario)) {
            throw new AccessDeniedException("Usuário não autenticado.");
        }
        return usuario;
    }

    public boolean isProducer(Usuario usuario) {
        return usuario.getRole() == UserRole.PRODUTOR;
    }

    public Set<Long> allowedOwnerIds(Usuario usuario) {
        if (!isProducer(usuario)) {
            return Set.of();
        }
        Set<Long> ids = new HashSet<>();
        if (usuario.getProprietario() != null && usuario.getProprietario().getId() != null) {
            ids.add(usuario.getProprietario().getId());
        }
        if (usuario.getId() != null) {
            ids.addAll(proprietarioRepository.findIdsByUsuarioId(usuario.getId()));
        }
        return Set.copyOf(ids);
    }

    public void assertCanAccess(Propriedade propriedade) {
        Usuario usuario = currentUser();
        if (!isProducer(usuario)) {
            return;
        }
        Long ownerId = propriedade == null || propriedade.getProprietario() == null
                ? null : propriedade.getProprietario().getId();
        if (ownerId == null || !allowedOwnerIds(usuario).contains(ownerId)) {
            throw new AccessDeniedException("Acesso negado a dados de outra fazenda.");
        }
    }
}

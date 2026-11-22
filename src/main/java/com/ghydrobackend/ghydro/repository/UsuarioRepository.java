package com.ghydrobackend.ghydro.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;

import com.ghydrobackend.ghydro.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    UserDetails findByEmail(String email);

    boolean existsByEmail(String email);

    Optional findUsuarioByEmail(String email);
}
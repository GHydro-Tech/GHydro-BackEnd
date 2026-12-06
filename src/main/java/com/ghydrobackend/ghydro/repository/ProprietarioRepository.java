package com.ghydrobackend.ghydro.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ghydrobackend.ghydro.model.Proprietario;

public interface ProprietarioRepository extends JpaRepository<Proprietario, Long>{

    boolean existsByCpf(String cpf);
}
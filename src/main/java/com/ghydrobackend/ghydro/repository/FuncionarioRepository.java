package com.ghydrobackend.ghydro.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ghydrobackend.ghydro.model.Funcionario;

public interface FuncionarioRepository extends JpaRepository<Funcionario, Long>{

    boolean existsByCpfFuncionario(String cpfFuncionario);
}
package com.ghydrobackend.ghydro.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ghydrobackend.ghydro.model.Funcionario;

@Repository
public interface FuncionarioRepository extends JpaRepository<Funcionario, Long>{

    boolean existsByCpfFuncionario(String cpfFuncionario);
}
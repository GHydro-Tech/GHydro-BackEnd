package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.model.Proprietario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProprietarioRepository extends JpaRepository<Proprietario, Long>{

    boolean existsByCpf(String cpf);

    @Query("select p.id from Proprietario p where p.usuarioId = :usuarioId")
    List<Long> findIdsByUsuarioId(Long usuarioId);

    Optional<Proprietario> findByUsuarioId(Long usuarioId);





}

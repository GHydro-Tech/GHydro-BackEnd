package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.model.Proprietario;
import com.ghydrobackend.ghydro.model.Setor;

import java.util.List;
import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SetorRepository extends JpaRepository<Setor, Long>{

    boolean existsByNomeAndPropriedadeId(String nome, Long propriedadeId);

    boolean existsByNomeAndPropriedadeIdAndIdNot(String nome, Long propriedadeId, Long id);

    // Setor -> Propriedade -> Proprietario
    List<Setor> findAllByPropriedadeProprietario(Proprietario proprietario);

    List<Setor> findAllByPropriedadeProprietarioIdIn(Collection<Long> proprietarioIds);

    List<Setor> findAllByPropriedadeIdOrderByIdAsc(Long propriedadeId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Setor s where s.id = :id")
    Optional<Setor> findByIdForUpdate(Long id);
}

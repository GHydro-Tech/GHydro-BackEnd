
package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.model.Proprietario;
import com.ghydrobackend.ghydro.model.Setor;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SetorRepository extends JpaRepository<Setor, Long> {

    boolean existsByNomeAndPropriedadeId(
            String nome, Long propriedadeId);

    boolean existsByNomeAndPropriedadeIdAndIdNot(
            String nome, Long propriedadeId, Long id);

    // Métodos originais
    List<Setor> findAllByPropriedadeProprietario(
            Proprietario proprietario);

    List<Setor> findByPropriedadeId(Long propriedadeId);

    // NOVO - Todos os setores de propriedades ativas
    List<Setor> findAllByPropriedadeAtivoTrue();

    // NOVO - Setores ativos de um proprietário
    List<Setor> findAllByPropriedadeProprietarioAndPropriedadeAtivoTrue(
            Proprietario proprietario);

    // NOVO - Setores de uma propriedade ativa
    List<Setor> findByPropriedadeIdAndPropriedadeAtivoTrue(
            Long propriedadeId);
}

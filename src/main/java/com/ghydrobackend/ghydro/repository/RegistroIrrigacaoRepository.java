
package com.ghydrobackend.ghydro.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ghydrobackend.ghydro.model.RegistroIrrigacao;

@Repository
public interface RegistroIrrigacaoRepository
        extends JpaRepository<RegistroIrrigacao, Long> {

    List<RegistroIrrigacao>
    findAllBySetorIdOrderByDataIrrigacaoDesc(Long setorId);

    List<RegistroIrrigacao>
    findAllBySetorPropriedadeIdOrderByDataIrrigacaoDesc(
            Long propriedadeId
    );
}

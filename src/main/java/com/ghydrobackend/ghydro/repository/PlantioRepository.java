
package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.model.Plantio;
import com.ghydrobackend.ghydro.model.Proprietario;

import java.util.List;

import com.ghydrobackend.ghydro.model.enums.StatusPlantio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlantioRepository extends JpaRepository<Plantio, Long> {

    // Todos os plantios de propriedades ativas
    List<Plantio> findAllBySetorPropriedadeAtivoTrue();

    // Plantios de propriedades ativas de um produtor
    List<Plantio>
    findAllBySetorPropriedadeProprietarioAndSetorPropriedadeAtivoTrue(
            Proprietario proprietario
    );

    // Plantios de um setor de propriedade ativa
    List<Plantio> findAllBySetorIdAndSetorPropriedadeAtivoTrue(
            Long setorId
    );

    List<Plantio> findAllBySetorIdAndStatusPlantio(
            Long setorId,
            StatusPlantio statusPlantio
    );
}

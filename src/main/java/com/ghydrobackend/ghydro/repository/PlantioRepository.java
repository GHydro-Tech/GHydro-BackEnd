package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.model.Plantio;
import com.ghydrobackend.ghydro.model.enums.StatusPlantio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface PlantioRepository extends JpaRepository<Plantio, Long>{
    List<Plantio> findAllBySetorPropriedadeProprietarioId(Long proprietarioId);

    List<Plantio> findAllBySetorPropriedadeProprietarioIdIn(Collection<Long> proprietarioIds);

    List<Plantio> findAllBySetorPropriedadeIdAndStatusPlantioIn(
            Long propriedadeId, Collection<StatusPlantio> status);

    List<Plantio> findAllBySetorIdOrderByDataPlantioDescIdDesc(Long setorId);

    boolean existsBySetorIdAndStatusPlantioIn(
            Long setorId, Collection<StatusPlantio> status);

    boolean existsBySetorIdAndStatusPlantioInAndIdNot(
            Long setorId, Collection<StatusPlantio> status, Long id);
}

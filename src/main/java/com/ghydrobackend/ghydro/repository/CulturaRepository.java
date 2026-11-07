package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.model.Cultura;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CulturaRepository extends JpaRepository<Cultura, Long>{

    boolean existsByNomePopularAndVariedade(String nomePopular, String variedade);

    boolean existsByNomePopularAndVariedadeAndIdNot(String nomePopular, String variedade, Long id);
}

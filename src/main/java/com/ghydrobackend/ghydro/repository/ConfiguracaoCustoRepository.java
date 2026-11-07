package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.model.ConfiguracaoCusto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConfiguracaoCustoRepository extends JpaRepository<ConfiguracaoCusto, Long>{

    boolean existsByPropriedadeId(Long propriedadeId);

    boolean existsByPropriedadeIdAndIdNot(Long propriedadeId, Long id);

    ConfiguracaoCusto findByPropriedadeId(Long propriedadeId);
}

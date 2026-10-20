package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.model.ConfiguracaoCusto;
import java.util.List;
import java.util.Collection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConfiguracaoCustoRepository extends JpaRepository<ConfiguracaoCusto, Long>{

    List<ConfiguracaoCusto> findAllByPropriedadeProprietarioIdIn(Collection<Long> proprietarioIds);

    boolean existsByPropriedadeId(Long propriedadeId);

    boolean existsByPropriedadeIdAndIdNot(Long propriedadeId, Long id);

}

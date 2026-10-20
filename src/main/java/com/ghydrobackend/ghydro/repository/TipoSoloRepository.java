package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.model.TipoSolo;
import java.util.List;
import java.util.Collection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TipoSoloRepository extends JpaRepository<TipoSolo, Long>{

    List<TipoSolo> findDistinctBySetoresPropriedadeProprietarioIdIn(Collection<Long> proprietarioIds);

    boolean existsByDescricao(String descricao);

    boolean existsByDescricaoAndIdNot(String descricao, Long id);
    
}

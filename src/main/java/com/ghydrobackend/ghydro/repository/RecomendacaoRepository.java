package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.model.Recomendacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Collection;

@Repository
public interface RecomendacaoRepository extends JpaRepository<Recomendacao, Long>{
    List<Recomendacao> findAllByPlantioSetorPropriedadeProprietarioIdIn(Collection<Long> proprietarioIds);
}

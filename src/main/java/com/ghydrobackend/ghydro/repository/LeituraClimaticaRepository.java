package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.model.LeituraClimatica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Collection;

@Repository
public interface LeituraClimaticaRepository extends JpaRepository<LeituraClimatica, Long>{

    List<LeituraClimatica> findDistinctByEstacaoMetereologicaPropriedadesProprietarioIdIn(Collection<Long> proprietarioIds);

    boolean existsByEstacaoMetereologicaIdAndDataHora(Long estacaoId, LocalDateTime dataHora);
    
}

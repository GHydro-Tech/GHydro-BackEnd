package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.model.LeituraClimatica;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface LeituraClimaticaRepository extends JpaRepository<LeituraClimatica, Long>{

    boolean existsByEstacaoMetereologicaIdAndDataHora(Long estacaoId, LocalDateTime dataHora);
    
}

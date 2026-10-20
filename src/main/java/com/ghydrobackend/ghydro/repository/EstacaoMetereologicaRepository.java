package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.dto.EstacaoReferenciaDTO;
import com.ghydrobackend.ghydro.model.EstacaoMetereologica;
import com.ghydrobackend.ghydro.model.Proprietario;

import java.util.List;
import java.util.Collection;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EstacaoMetereologicaRepository extends JpaRepository<EstacaoMetereologica, Long>{

    List<EstacaoMetereologica> findAllByPropriedadesProprietario(Proprietario proprietario);

    List<EstacaoMetereologica> findDistinctByPropriedadesProprietarioIdIn(Collection<Long> proprietarioIds);

    @Query("""
            select distinct new com.ghydrobackend.ghydro.dto.EstacaoReferenciaDTO(
                e.id, e.nome, e.tipo, e.latitude, e.longitude)
            from Propriedade p join p.estacoes e
            where p.id = :propriedadeId
            order by e.id asc
            """)
    List<EstacaoReferenciaDTO> findReferenciasByPropriedadeId(@Param("propriedadeId") Long propriedadeId);
    
}

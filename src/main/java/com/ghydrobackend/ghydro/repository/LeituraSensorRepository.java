package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.model.LeituraSensor;
import com.ghydrobackend.ghydro.model.enums.TipoSensor;
import com.ghydrobackend.ghydro.model.enums.UnidadeMedida;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Collection;

@Repository
public interface LeituraSensorRepository extends JpaRepository<LeituraSensor, Long>{

    List<LeituraSensor> findAllBySensorSetorPropriedadeProprietarioIdIn(Collection<Long> proprietarioIds);

    boolean existsBySensorIdAndTimestamp(Long sensorId, LocalDateTime timestamp);

    @Query("""
            select distinct leitura from LeituraSensor leitura
            join leitura.sensor sensor
            join sensor.tipos tipo
            where sensor.setor.propriedade.id = :propriedadeId
              and tipo = :tipo
              and leitura.unidadeMedida = :unidade
              and leitura.timestamp <= :agora
              and leitura.valorTratado between 0 and 100
            order by leitura.timestamp desc, leitura.id desc
            """)
    List<LeituraSensor> findLeiturasPorPropriedadeTipoEUnidade(
            @Param("propriedadeId") Long propriedadeId,
            @Param("tipo") TipoSensor tipo,
            @Param("unidade") UnidadeMedida unidade,
            @Param("agora") LocalDateTime agora,
            Pageable pageable);
    
}

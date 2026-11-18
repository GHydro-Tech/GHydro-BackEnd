
package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.model.LeituraSensor;
import com.ghydrobackend.ghydro.model.enums.UnidadeMedida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LeituraSensorRepository
        extends JpaRepository<LeituraSensor, Long> {

    boolean existsBySensorIdAndTimestamp(
            Long sensorId,
            LocalDateTime timestamp
    );

    List<LeituraSensor> findBySensorIdOrderByTimestampAsc(
            Long sensorId
    );

    @Query("""
        SELECT MAX(l.timestamp)
        FROM LeituraSensor l
        WHERE l.sensor.id = :sensorId
    """)
    LocalDateTime buscarUltimaLeitura(
            @Param("sensorId") Long sensorId
    );

    // Busca a leitura percentual mais recente de um sensor
    Optional<LeituraSensor>
    findFirstBySensorIdAndUnidadeMedidaOrderByTimestampDesc(
            Long sensorId,
            UnidadeMedida unidadeMedida
    );
}


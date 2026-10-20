
package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.model.Proprietario;
import com.ghydrobackend.ghydro.model.Sensor;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SensorRepository extends JpaRepository<Sensor, Long> {

    // Métodos originais
    List<Sensor> findAllBySetorPropriedadeProprietario(
            Proprietario proprietario);

    List<Sensor> findAllBySetorId(Long setorId);

    List<Sensor> findAllBySetorIdAndSetorPropriedadeProprietario(
            Long setorId,
            Proprietario proprietario
    );

    // NOVO - Todos os sensores de propriedades ativas
    List<Sensor> findAllBySetorPropriedadeAtivoTrue();

    // NOVO - Sensores ativos de um proprietário
    List<Sensor> findAllBySetorPropriedadeProprietarioAndSetorPropriedadeAtivoTrue(
            Proprietario proprietario
    );

    // NOVO - Sensores de um setor cuja propriedade está ativa
    List<Sensor> findAllBySetorIdAndSetorPropriedadeAtivoTrue(
            Long setorId
    );

    // NOVO - Sensores de setor ativo pertencente ao produtor
    List<Sensor> findAllBySetorIdAndSetorPropriedadeProprietarioAndSetorPropriedadeAtivoTrue(
            Long setorId,
            Proprietario proprietario
    );
}

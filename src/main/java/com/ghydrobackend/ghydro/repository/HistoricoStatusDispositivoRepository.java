
package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.model.HistoricoStatusDispositivo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HistoricoStatusDispositivoRepository
        extends JpaRepository<HistoricoStatusDispositivo, Long> {

    // Histórico completo de um dispositivo,
    // começando pela alteração mais recente
    List<HistoricoStatusDispositivo>
    findAllByDispositivoIdOrderByDataAlteracaoDesc(Long dispositivoId);
}

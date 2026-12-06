package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.model.Manutencao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ManutencaoRepository extends JpaRepository<Manutencao, Long> {
    
    // Filtra o "prontuário médico" de um equipamento específico
    List<Manutencao> findByEquipamentoIdAndTipoEquipamento(Long equipamentoId, String tipoEquipamento);

    List<Manutencao>
    findByEquipamentoIdAndTipoEquipamentoOrderByDataManutencaoDescIdDesc(
            Long equipamentoId,
            String tipoEquipamento
    );
}
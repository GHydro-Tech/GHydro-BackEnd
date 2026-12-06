package com.ghydrobackend.ghydro.service;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ghydrobackend.ghydro.model.Manutencao;
import com.ghydrobackend.ghydro.model.enums.TipoManutencao;
import com.ghydrobackend.ghydro.repository.ManutencaoRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class ManutencaoService {

    private final ManutencaoRepository manutencaoRepository;

    public Manutencao salvarManutencao(Manutencao manutencao) {
        return manutencaoRepository.save(manutencao);
    }

    public List<Manutencao> listarManutencoes() {
        return manutencaoRepository.findAll();
    }

    public List<Manutencao> buscarPorEquipamento(Long equipamentoId, String tipoEquipamento) {
        return manutencaoRepository.findByEquipamentoIdAndTipoEquipamento(equipamentoId, tipoEquipamento);
    }

    public Manutencao buscarPorId(Long id) {
        return manutencaoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Registro de manutenção não encontrado."));
    }

    public Manutencao atualizarManutencao(Long id, Manutencao dadosAtualizados) {
        Manutencao manutencao = buscarPorId(id);
        
        manutencao.setEquipamentoId(dadosAtualizados.getEquipamentoId());
        manutencao.setTipoEquipamento(dadosAtualizados.getTipoEquipamento());
        manutencao.setTipoManutencao(dadosAtualizados.getTipoManutencao());
        manutencao.setDataManutencao(dadosAtualizados.getDataManutencao());
        manutencao.setDescricaoProblema(dadosAtualizados.getDescricaoProblema());
        manutencao.setSolucaoAplicada(dadosAtualizados.getSolucaoAplicada());
        manutencao.setTecnicoResponsavel(dadosAtualizados.getTecnicoResponsavel());

        return manutencaoRepository.save(manutencao);
    }

    public void deletarManutencao(Long id) {
        Manutencao manutencao = buscarPorId(id);
        manutencaoRepository.delete(manutencao);
    }

    public List<TipoManutencao> listarTiposManutencao() {
        return Arrays.asList(TipoManutencao.values());
    }

    public List<Manutencao> listarPorEquipamento(
            Long equipamentoId,
            String tipoEquipamento) {

        return manutencaoRepository
                .findByEquipamentoIdAndTipoEquipamentoOrderByDataManutencaoDescIdDesc(
                        equipamentoId,
                        tipoEquipamento
                );
    }
}
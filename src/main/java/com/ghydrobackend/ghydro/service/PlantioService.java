package com.ghydrobackend.ghydro.service;

import com.ghydrobackend.ghydro.model.Cultura;
import com.ghydrobackend.ghydro.model.Plantio;
import com.ghydrobackend.ghydro.model.Setor;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.model.enums.StatusPlantio;
import com.ghydrobackend.ghydro.security.FarmAccessService;
import com.ghydrobackend.ghydro.repository.CulturaRepository;
import com.ghydrobackend.ghydro.repository.PlantioRepository;
import com.ghydrobackend.ghydro.repository.SetorRepository;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
public class PlantioService {

    @Autowired
    private PlantioRepository plantioRepository;

    @Autowired
    private CulturaRepository culturaRepository;

    @Autowired
    private SetorRepository setorRepository;

    @Autowired
    private FarmAccessService farmAccessService;

    private static final List<StatusPlantio> STATUS_ATIVOS =
            List.of(StatusPlantio.PLANEJADO, StatusPlantio.EM_ANDAMENTO);

    // LISTAR
    @Transactional(readOnly = true)
    public List<Plantio> listarPlantio() {
        Usuario usuario = farmAccessService.currentUser();
        if (farmAccessService.isProducer(usuario)) {
            Set<Long> ids = farmAccessService.allowedOwnerIds(usuario);
            return ids.isEmpty() ? List.of()
                    : plantioRepository.findAllBySetorPropriedadeProprietarioIdIn(ids);
        }
        return plantioRepository.findAll();
    }

    // BUSCAR POR ID
    public Plantio buscarPorId(Long id) {
        Plantio plantio = plantioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Plantio não encontrado com o ID: " + id));
        farmAccessService.assertCanAccess(
                plantio.getSetor() == null ? null : plantio.getSetor().getPropriedade());
        return plantio;
    }

    // SALVAR
    @Transactional
    public Plantio salvarPlantio(Plantio plantio) {
        validarCamposObrigatorios(plantio);
        validarDatas(plantio);
        carregarDependencias(plantio);

        if (plantio.getStatusPlantio() == null) {
            plantio.setStatusPlantio(StatusPlantio.PLANEJADO);
        }

        if (STATUS_ATIVOS.contains(plantio.getStatusPlantio()) &&
                plantioRepository.existsBySetorIdAndStatusPlantioIn(
                        plantio.getSetor().getId(), STATUS_ATIVOS)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O setor já possui um plantio ativo.");
        }

        return plantioRepository.save(plantio);
    }

    // ATUALIZAR
    @Transactional
    public Plantio atualizarPlantio(Long id, Plantio plantioAtualizado) {

        Plantio plantioExistente = buscarPorId(id);

        if (plantioExistente.getDataColheitaReal() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "O ciclo com colheita registrada não pode ser alterado.");
        }

        validarCamposObrigatorios(plantioAtualizado);
        validarDatas(plantioAtualizado);
        if (plantioAtualizado.getStatusPlantio() == null) {
            throw new IllegalArgumentException("O status do plantio é obrigatório na atualização.");
        }

        // ------------------------------
        //  REGRAS DE TRANSIÇÃO DE STATUS
        // ------------------------------

        StatusPlantio antigo = plantioExistente.getStatusPlantio();
        StatusPlantio novo = plantioAtualizado.getStatusPlantio();

        // Não permitir retroceder status quando já CONCLUÍDO
        if (antigo == StatusPlantio.CONCLUIDO && novo != StatusPlantio.CONCLUIDO) {
            throw new IllegalArgumentException("Não é possível alterar um plantio que já foi CONCLUÍDO.");
        }

        // Não permite pular de PLANEJADO direto para CONCLUIDO
        if (antigo == StatusPlantio.PLANEJADO && novo == StatusPlantio.CONCLUIDO) {
            throw new IllegalArgumentException(
                    "O plantio deve estar EM_ANDAMENTO antes de ser CONCLUÍDO."
            );
        }

        // ------------------------------
        // DEPENDÊNCIAS
        // ------------------------------

        if (plantioAtualizado.getCultura() != null) {
            Cultura c = culturaRepository.findById(plantioAtualizado.getCultura().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Cultura não encontrada."));
            plantioExistente.setCultura(c);
        }

        if (plantioAtualizado.getSetor() != null) {
            Setor s = setorRepository.findByIdForUpdate(plantioAtualizado.getSetor().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Setor não encontrado."));
            plantioExistente.setSetor(s);
        } else {
            setorRepository.findByIdForUpdate(plantioExistente.getSetor().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Setor não encontrado."));
        }

        if (STATUS_ATIVOS.contains(novo) &&
                plantioRepository.existsBySetorIdAndStatusPlantioInAndIdNot(
                        plantioExistente.getSetor().getId(), STATUS_ATIVOS, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O setor já possui um plantio ativo.");
        }

        // ------------------------------
        // CAMPOS SIMPLES
        // ------------------------------
        plantioExistente.setDataPlantio(plantioAtualizado.getDataPlantio());
        plantioExistente.setDataColheitaEstimada(plantioAtualizado.getDataColheitaEstimada());
        plantioExistente.setStatusPlantio(plantioAtualizado.getStatusPlantio());

        return plantioRepository.save(plantioExistente);
    }

    // DELETAR
    public void deletarPlantio(Long id) {
        Plantio plantio = plantioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Plantio não encontrado para exclusão."));
        if (plantio.getDataColheitaReal() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "O ciclo com colheita registrada deve permanecer no histórico.");
        }
        plantioRepository.deleteById(id);
    }

    // -----------------------------------
    // MÉTODOS AUXILIARES
    // -----------------------------------

    private void validarCamposObrigatorios(Plantio p) {
        if (p.getDataPlantio() == null) {
            throw new IllegalArgumentException("A data do plantio é obrigatória.");
        }
        if (p.getCultura() == null || p.getCultura().getId() == null) {
            throw new IllegalArgumentException("A cultura é obrigatória.");
        }
        if (p.getSetor() == null || p.getSetor().getId() == null) {
            throw new IllegalArgumentException("O setor é obrigatório.");
        }
    }

    private void validarDatas(Plantio p) {
        LocalDate plantio = p.getDataPlantio();
        LocalDate colheita = p.getDataColheitaEstimada();

        if (colheita != null) {
            if (colheita.isBefore(plantio)) {
                throw new IllegalArgumentException("A data estimada de colheita não pode ser antes da data de plantio.");
            }
            if (colheita.isEqual(plantio)) {
                throw new IllegalArgumentException("A colheita não pode ocorrer no mesmo dia do plantio.");
            }
        }
    }

    private void carregarDependencias(Plantio p) {
        // Cultura
        Cultura cultura = culturaRepository.findById(p.getCultura().getId())
                .orElseThrow(() -> new EntityNotFoundException("Cultura informada não existe."));
        p.setCultura(cultura);

        // Setor
        Setor setor = setorRepository.findByIdForUpdate(p.getSetor().getId())
                .orElseThrow(() -> new EntityNotFoundException("Setor informado não existe."));
        p.setSetor(setor);
    }
}

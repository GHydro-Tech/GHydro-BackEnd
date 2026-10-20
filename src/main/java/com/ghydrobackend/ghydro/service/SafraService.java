package com.ghydrobackend.ghydro.service;

import com.ghydrobackend.ghydro.dto.NovaColheitaDTO;
import com.ghydrobackend.ghydro.dto.NovoPlantioDTO;
import com.ghydrobackend.ghydro.dto.PlantioSafraDTO;
import com.ghydrobackend.ghydro.dto.SetorSafraDTO;
import com.ghydrobackend.ghydro.model.Cultura;
import com.ghydrobackend.ghydro.model.Plantio;
import com.ghydrobackend.ghydro.model.Propriedade;
import com.ghydrobackend.ghydro.model.Setor;
import com.ghydrobackend.ghydro.model.enums.StatusPlantio;
import com.ghydrobackend.ghydro.repository.CulturaRepository;
import com.ghydrobackend.ghydro.repository.PlantioRepository;
import com.ghydrobackend.ghydro.repository.PropriedadeRepository;
import com.ghydrobackend.ghydro.repository.SetorRepository;
import com.ghydrobackend.ghydro.security.FarmAccessService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SafraService {
    private static final List<StatusPlantio> STATUS_ATIVOS =
            List.of(StatusPlantio.PLANEJADO, StatusPlantio.EM_ANDAMENTO);

    private final PropriedadeRepository propriedadeRepository;
    private final FarmAccessService farmAccessService;
    private final SetorRepository setorRepository;
    private final PlantioRepository plantioRepository;
    private final CulturaRepository culturaRepository;

    public SafraService(PropriedadeRepository propriedadeRepository, FarmAccessService farmAccessService,
                        SetorRepository setorRepository,
                        PlantioRepository plantioRepository, CulturaRepository culturaRepository) {
        this.propriedadeRepository = propriedadeRepository;
        this.farmAccessService = farmAccessService;
        this.setorRepository = setorRepository;
        this.plantioRepository = plantioRepository;
        this.culturaRepository = culturaRepository;
    }

    @Transactional(readOnly = true)
    public List<SetorSafraDTO> listarSetores(Long propriedadeId) {
        exigirPropriedadeAcessivel(propriedadeId);
        Map<Long, Plantio> ativosPorSetor = plantioRepository
                .findAllBySetorPropriedadeIdAndStatusPlantioIn(propriedadeId, STATUS_ATIVOS)
                .stream()
                .sorted(Comparator.comparing(Plantio::getDataPlantio,
                                Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(Plantio::getId, Comparator.reverseOrder()))
                .collect(Collectors.toMap(p -> p.getSetor().getId(), Function.identity(),
                        (primeiro, ignorado) -> primeiro));

        return setorRepository.findAllByPropriedadeIdOrderByIdAsc(propriedadeId).stream()
                .map(setor -> {
                    Plantio ativo = ativosPorSetor.get(setor.getId());
                    return new SetorSafraDTO(setor.getId(), setor.getNome(),
                            ativo == null ? "EM_DESCANSO" : "SAFRA_ATIVA",
                            ativo == null ? null : paraDTO(ativo));
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PlantioSafraDTO> listarHistorico(Long propriedadeId, Long setorId) {
        exigirPropriedadeAcessivel(propriedadeId);
        exigirSetorDaPropriedade(propriedadeId, setorId);
        return plantioRepository.findAllBySetorIdOrderByDataPlantioDescIdDesc(setorId)
                .stream().map(this::paraDTO).toList();
    }

    @Transactional
    public PlantioSafraDTO iniciarPlantio(Long propriedadeId, Long setorId, NovoPlantioDTO pedido) {
        exigirPropriedadeAcessivel(propriedadeId);
        if (pedido == null || pedido.culturaId() == null || pedido.dataPlantio() == null) {
            throw erro(HttpStatus.BAD_REQUEST, "Informe cultura e data do plantio.");
        }
        if (pedido.dataPlantio().isAfter(LocalDate.now())) {
            throw erro(HttpStatus.BAD_REQUEST, "A data do plantio não pode ser futura.");
        }
        if (pedido.dataColheitaEstimada() != null &&
                !pedido.dataColheitaEstimada().isAfter(pedido.dataPlantio())) {
            throw erro(HttpStatus.BAD_REQUEST,
                    "A colheita estimada deve ser posterior à data do plantio.");
        }

        // O bloqueio do setor serializa dois pedidos simultâneos para o mesmo setor.
        Setor setor = exigirSetorDaPropriedadeComBloqueio(propriedadeId, setorId);
        if (plantioRepository.existsBySetorIdAndStatusPlantioIn(setorId, STATUS_ATIVOS)) {
            throw erro(HttpStatus.CONFLICT, "O setor já possui um plantio ativo.");
        }
        Cultura cultura = culturaRepository.findById(pedido.culturaId())
                .orElseThrow(() -> erro(HttpStatus.BAD_REQUEST, "Cultura não encontrada."));
        Plantio plantio = new Plantio();
        plantio.setSetor(setor);
        plantio.setCultura(cultura);
        plantio.setDataPlantio(pedido.dataPlantio());
        plantio.setDataColheitaEstimada(pedido.dataColheitaEstimada());
        plantio.setStatusPlantio(StatusPlantio.EM_ANDAMENTO);
        return paraDTO(plantioRepository.save(plantio));
    }

    @Transactional
    public PlantioSafraDTO registrarColheita(Long propriedadeId, Long setorId, Long plantioId,
                                             NovaColheitaDTO pedido) {
        exigirPropriedadeAcessivel(propriedadeId);
        if (pedido == null || pedido.dataColheita() == null) {
            throw erro(HttpStatus.BAD_REQUEST, "Informe a data da colheita.");
        }

        exigirSetorDaPropriedadeComBloqueio(propriedadeId, setorId);
        Plantio plantio = plantioRepository.findById(plantioId)
                .filter(p -> p.getSetor() != null && setorId.equals(p.getSetor().getId()))
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Plantio não encontrado neste setor."));
        if (plantio.getStatusPlantio() != StatusPlantio.EM_ANDAMENTO ||
                plantio.getDataColheitaReal() != null) {
            throw erro(HttpStatus.CONFLICT, "Este plantio não está ativo ou já foi colhido.");
        }
        if (plantio.getDataPlantio() == null) {
            throw erro(HttpStatus.CONFLICT,
                    "O plantio não possui data de início. Solicite a correção do cadastro no sistema web.");
        }
        if (pedido.dataColheita().isBefore(plantio.getDataPlantio()) ||
                pedido.dataColheita().isAfter(LocalDate.now())) {
            throw erro(HttpStatus.BAD_REQUEST,
                    "A data da colheita deve estar entre o plantio e a data atual.");
        }

        plantio.setDataColheitaReal(pedido.dataColheita());
        plantio.setStatusPlantio(StatusPlantio.CONCLUIDO);
        return paraDTO(plantioRepository.save(plantio));
    }

    private void exigirPropriedadeAcessivel(Long propriedadeId) {
        Propriedade propriedade = propriedadeRepository.findById(propriedadeId)
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Fazenda não encontrada."));
        farmAccessService.assertCanAccess(propriedade);
    }

    private Setor exigirSetorDaPropriedade(Long propriedadeId, Long setorId) {
        return setorRepository.findById(setorId)
                .filter(setor -> setor.getPropriedade() != null &&
                        propriedadeId.equals(setor.getPropriedade().getId()))
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Setor não encontrado nesta fazenda."));
    }

    private Setor exigirSetorDaPropriedadeComBloqueio(Long propriedadeId, Long setorId) {
        return setorRepository.findByIdForUpdate(setorId)
                .filter(setor -> setor.getPropriedade() != null &&
                        propriedadeId.equals(setor.getPropriedade().getId()))
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Setor não encontrado nesta fazenda."));
    }

    private PlantioSafraDTO paraDTO(Plantio plantio) {
        Setor setor = plantio.getSetor();
        Cultura cultura = plantio.getCultura();
        return new PlantioSafraDTO(plantio.getId(), setor.getId(), setor.getNome(),
                cultura == null ? null : cultura.getId(),
                cultura == null ? null : cultura.getNomePopular(),
                plantio.getDataPlantio(), plantio.getDataColheitaEstimada(),
                plantio.getStatusPlantio(), plantio.getDataColheitaReal());
    }

    private ResponseStatusException erro(HttpStatus status, String mensagem) {
        return new ResponseStatusException(status, mensagem);
    }
}

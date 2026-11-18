
package com.ghydrobackend.ghydro.service;

import com.ghydrobackend.ghydro.model.Cultura;
import com.ghydrobackend.ghydro.model.Plantio;
import com.ghydrobackend.ghydro.model.Setor;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.model.enums.StatusPlantio;
import com.ghydrobackend.ghydro.model.enums.UserRole;

import com.ghydrobackend.ghydro.repository.CulturaRepository;
import com.ghydrobackend.ghydro.repository.PlantioRepository;
import com.ghydrobackend.ghydro.repository.UsuarioRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Service
public class PlantioService {

    @Autowired
    private PlantioRepository plantioRepository;

    @Autowired
    private CulturaRepository culturaRepository;

    @Autowired
    private SetorService setorService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // ==========================================
    // USUÁRIO LOGADO
    // ==========================================

    private Usuario obterUsuarioLogado() {

        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {
            throw new AccessDeniedException(
                    "Usuário não autenticado."
            );
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof Usuario) {
            return (Usuario) principal;
        }

        if (principal instanceof String) {

            Usuario usuario = (Usuario) usuarioRepository
                    .findByEmail((String) principal);

            if (usuario != null) {
                return usuario;
            }
        }

        throw new AccessDeniedException(
                "Não foi possível identificar o usuário logado."
        );
    }

    // ==========================================
    // LISTAR PLANTIOS DE PROPRIEDADES ATIVAS
    // ==========================================

    public List<Plantio> listarPlantio() {

        Usuario usuarioLogado = obterUsuarioLogado();

        if (usuarioLogado.getRole() == UserRole.PRODUTOR) {

            if (usuarioLogado.getProprietario() == null) {
                return Collections.emptyList();
            }

            return plantioRepository
                    .findAllBySetorPropriedadeProprietarioAndSetorPropriedadeAtivoTrue(
                            usuarioLogado.getProprietario()
                    );
        }

        return plantioRepository
                .findAllBySetorPropriedadeAtivoTrue();
    }

    // ==========================================
    // BUSCAR PLANTIO POR ID
    // ==========================================

    public Plantio buscarPorId(Long id) {

        Plantio plantio = plantioRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Plantio não encontrado com ID: " + id
                        )
                );

        if (plantio.getSetor() == null) {
            throw new EntityNotFoundException(
                    "Plantio não possui setor vinculado."
            );
        }

        // Verifica se a propriedade está ativa
        // e se o usuário tem acesso ao setor
        setorService.buscarPorId(
                plantio.getSetor().getId()
        );

        return plantio;
    }

    // ==========================================
    // SALVAR PLANTIO
    // ==========================================

    @Transactional
    public Plantio salvarPlantio(Plantio plantio) {

        // Define o status antes da validação
        if (plantio.getStatusPlantio() == null) {
            plantio.setStatusPlantio(StatusPlantio.PLANEJADO);
        }

        validarCamposObrigatorios(plantio);
        validarDatas(plantio);
        carregarDependencias(plantio);

        return plantioRepository.save(plantio);
    }

    // ==========================================
    // ATUALIZAR PLANTIO
    // ==========================================

    @Transactional
    public Plantio atualizarPlantio(
            Long id,
            Plantio plantioAtualizado) {

        Plantio plantioExistente = buscarPorId(id);

        validarCamposObrigatorios(plantioAtualizado);
        validarDatas(plantioAtualizado);

        StatusPlantio antigo =
                plantioExistente.getStatusPlantio();

        StatusPlantio novo =
                plantioAtualizado.getStatusPlantio();

        // Não permite reabrir um plantio concluído
        if (antigo == StatusPlantio.CONCLUIDO &&
                novo != StatusPlantio.CONCLUIDO) {

            throw new IllegalArgumentException(
                    "Não é possível alterar um plantio que já foi CONCLUÍDO."
            );
        }

        // Não permite concluir diretamente um plantio planejado
        if (antigo == StatusPlantio.PLANEJADO &&
                novo == StatusPlantio.CONCLUIDO) {

            throw new IllegalArgumentException(
                    "O plantio deve estar EM_ANDAMENTO antes de ser CONCLUÍDO."
            );
        }

        // Atualiza a cultura
        if (plantioAtualizado.getCultura() != null) {

            Cultura cultura = culturaRepository
                    .findById(
                            plantioAtualizado.getCultura().getId()
                    )
                    .orElseThrow(() ->
                            new EntityNotFoundException(
                                    "Cultura não encontrada."
                            )
                    );

            plantioExistente.setCultura(cultura);
        }

        // Atualiza o setor somente se estiver ativo
        if (plantioAtualizado.getSetor() != null) {

            Setor setor = setorService.buscarPorId(
                    plantioAtualizado.getSetor().getId()
            );

            plantioExistente.setSetor(setor);
        }

        plantioExistente.setDataPlantio(
                plantioAtualizado.getDataPlantio()
        );

        plantioExistente.setDataColheitaEstimada(
                plantioAtualizado.getDataColheitaEstimada()
        );

        plantioExistente.setStatusPlantio(
                plantioAtualizado.getStatusPlantio()
        );

        plantioExistente.setDataColheitaReal(
                plantioAtualizado.getDataColheitaReal()
        );

        return plantioRepository.save(plantioExistente);
    }

    // ==========================================
    // EXCLUIR PLANTIO
    // ==========================================

    @Transactional
    public void deletarPlantio(Long id) {

        // Impede exclusão em propriedades desativadas
        Plantio plantio = buscarPorId(id);

        plantioRepository.delete(plantio);
    }

    // ==========================================
    // MÉTODOS AUXILIARES
    // ==========================================

    private void validarCamposObrigatorios(Plantio p) {

        if (p.getDataPlantio() == null) {
            throw new IllegalArgumentException(
                    "A data do plantio é obrigatória."
            );
        }

        if (p.getStatusPlantio() == null) {
            throw new IllegalArgumentException(
                    "O status do plantio é obrigatório."
            );
        }

        if (p.getCultura() == null ||
                p.getCultura().getId() == null) {

            throw new IllegalArgumentException(
                    "A cultura é obrigatória."
            );
        }

        if (p.getSetor() == null ||
                p.getSetor().getId() == null) {

            throw new IllegalArgumentException(
                    "O setor é obrigatório."
            );
        }
    }

    private void validarDatas(Plantio p) {

        LocalDate dataPlantio = p.getDataPlantio();
        LocalDate colheita = p.getDataColheitaEstimada();

        if (colheita != null) {

            if (colheita.isBefore(dataPlantio)) {
                throw new IllegalArgumentException(
                        "A data estimada de colheita não pode ser antes da data de plantio."
                );
            }

            if (colheita.isEqual(dataPlantio)) {
                throw new IllegalArgumentException(
                        "A colheita não pode ocorrer no mesmo dia do plantio."
                );
            }
        }
    }

    private void carregarDependencias(Plantio plantio) {

        // Cultura
        Cultura cultura = culturaRepository
                .findById(plantio.getCultura().getId())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Cultura informada não existe."
                        )
                );

        plantio.setCultura(cultura);

        // Setor - valida propriedade ativa e permissão
        Setor setor = setorService.buscarPorId(
                plantio.getSetor().getId()
        );

        plantio.setSetor(setor);
    }

    // ==========================================
    // LISTAR PLANTIOS ATIVOS DE UM SETOR
    // ==========================================

    @Transactional(readOnly = true)
    public List<Plantio> listarPlantiosAtivosPorSetor(Long setorId) {

        // Valida se o setor existe e se o usuário
        // possui permissão para acessar a propriedade
        setorService.buscarPorId(setorId);

        // Busca somente os plantios em andamento
        return plantioRepository.findAllBySetorIdAndStatusPlantio(
                setorId,
                StatusPlantio.EM_ANDAMENTO
        );
    }
}

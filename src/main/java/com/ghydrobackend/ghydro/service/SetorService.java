
package com.ghydrobackend.ghydro.service;

import com.ghydrobackend.ghydro.model.Propriedade;
import com.ghydrobackend.ghydro.model.Setor;
import com.ghydrobackend.ghydro.model.TipoSolo;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.model.enums.UserRole;

import com.ghydrobackend.ghydro.repository.SetorRepository;
import com.ghydrobackend.ghydro.repository.TipoSoloRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class SetorService {

    @Autowired
    private SetorRepository setorRepository;

    @Autowired
    private PropriedadeService propriedadeService;

    @Autowired
    private TipoSoloRepository tipoSoloRepository;

    // ==========================================
    // USUÁRIO LOGADO
    // ==========================================

    private Usuario obterUsuarioLogado() {

        Object principal = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        if (!(principal instanceof Usuario)) {
            throw new AccessDeniedException(
                    "Usuário não autenticado ou inválido."
            );
        }

        return (Usuario) principal;
    }

    // ==========================================
    // LISTAR SETORES DE PROPRIEDADES ATIVAS
    // ==========================================

    public List<Setor> listarSetor() {

        Usuario usuarioLogado = obterUsuarioLogado();

        if (usuarioLogado.getRole() == UserRole.PRODUTOR) {

            if (usuarioLogado.getProprietario() == null) {
                return Collections.emptyList();
            }

            return setorRepository
                    .findAllByPropriedadeProprietarioAndPropriedadeAtivoTrue(
                            usuarioLogado.getProprietario()
                    );
        }

        return setorRepository.findAllByPropriedadeAtivoTrue();
    }

    // ==========================================
    // BUSCAR SETOR POR ID
    // ==========================================

    public Setor buscarPorId(Long id) {

        Setor setor = setorRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Setor não encontrado com ID: " + id
                        )
                );

        // Verifica se a propriedade está ativa
        // e se o usuário possui acesso a ela
        propriedadeService.buscarPorId(
                setor.getPropriedade().getId()
        );

        return setor;
    }

    // ==========================================
    // CADASTRAR SETOR
    // ==========================================

    @Transactional
    public Setor salvarSetor(Setor setor) {

        validarCamposObrigatorios(setor);
        carregarDependencias(setor);

        if (setorRepository.existsByNomeAndPropriedadeId(
                setor.getNome(),
                setor.getPropriedade().getId())) {

            throw new IllegalArgumentException(
                    "Já existe um setor chamado '" +
                            setor.getNome() + "' nesta propriedade."
            );
        }

        return setorRepository.save(setor);
    }

    // ==========================================
    // ATUALIZAR SETOR
    // ==========================================

    @Transactional
    public Setor atualizarSetor(
            Long id,
            Setor setorAtualizado) {

        Setor setorExistente = buscarPorId(id);

        validarCamposObrigatorios(setorAtualizado);

        if (setorAtualizado.getPropriedade() != null) {

            Propriedade propriedade = buscarPropriedade(
                    setorAtualizado.getPropriedade().getId()
            );

            setorExistente.setPropriedade(propriedade);
        }

        if (setorAtualizado.getTipoSolo() != null) {

            TipoSolo solo = buscarTipoSolo(
                    setorAtualizado.getTipoSolo().getId()
            );

            setorExistente.setTipoSolo(solo);
        }

        setorExistente.setNome(setorAtualizado.getNome());

        setorExistente.setPoligonoGeografico(
                setorAtualizado.getPoligonoGeografico()
        );

        boolean nomeJaExiste = setorRepository
                .existsByNomeAndPropriedadeIdAndIdNot(
                        setorExistente.getNome(),
                        setorExistente.getPropriedade().getId(),
                        id
                );

        if (nomeJaExiste) {
            throw new IllegalArgumentException(
                    "Já existe outro setor com este nome nesta propriedade."
            );
        }

        return setorRepository.save(setorExistente);
    }

    // ==========================================
    // EXCLUIR SETOR
    // ==========================================

    @Transactional
    public void deletarSetor(Long id) {

        Setor setor = buscarPorId(id);

        setorRepository.delete(setor);
    }

    // ==========================================
    // LISTAR SETORES POR PROPRIEDADE
    // ==========================================

    public List<Setor> listarPorPropriedade(
            Long propriedadeId) {

        // Impede acesso a propriedades inativas
        // ou pertencentes a outro produtor
        propriedadeService.buscarPorId(propriedadeId);

        return setorRepository
                .findByPropriedadeIdAndPropriedadeAtivoTrue(
                        propriedadeId
                );
    }

    // ==========================================
    // MÉTODOS AUXILIARES
    // ==========================================

    private void validarCamposObrigatorios(Setor setor) {

        if (setor.getNome() == null ||
                setor.getNome().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "O nome do setor é obrigatório."
            );
        }

        if (setor.getPoligonoGeografico() == null ||
                setor.getPoligonoGeografico().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "O polígono geográfico é obrigatório."
            );
        }
    }

    private void carregarDependencias(Setor setor) {

        if (setor.getPropriedade() == null ||
                setor.getPropriedade().getId() == null) {

            throw new IllegalArgumentException(
                    "A propriedade é obrigatória."
            );
        }

        setor.setPropriedade(
                buscarPropriedade(
                        setor.getPropriedade().getId()
                )
        );

        if (setor.getTipoSolo() == null ||
                setor.getTipoSolo().getId() == null) {

            throw new IllegalArgumentException(
                    "O tipo de solo é obrigatório."
            );
        }

        setor.setTipoSolo(
                buscarTipoSolo(
                        setor.getTipoSolo().getId()
                )
        );
    }

    private Propriedade buscarPropriedade(Long id) {

        return propriedadeService.buscarPorId(id);
    }

    private TipoSolo buscarTipoSolo(Long id) {

        return tipoSoloRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Tipo de Solo não encontrado (ID: " + id + ")"
                        )
                );
    }
}

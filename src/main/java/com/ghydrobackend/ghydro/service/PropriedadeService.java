
package com.ghydrobackend.ghydro.service;

import com.ghydrobackend.ghydro.dto.EstacaoReferenciaDTO;
import com.ghydrobackend.ghydro.model.EstacaoMetereologica;
import com.ghydrobackend.ghydro.model.Propriedade;
import com.ghydrobackend.ghydro.model.Proprietario;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.model.enums.UserRole;
import com.ghydrobackend.ghydro.repository.PropriedadeRepository;
import com.ghydrobackend.ghydro.repository.ProprietarioRepository;
import com.ghydrobackend.ghydro.repository.UsuarioRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Service
public class PropriedadeService {

    @Autowired
    private PropriedadeRepository propriedadeRepository;

    @Autowired
    private ProprietarioRepository proprietarioRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // ==========================================
    // USUÁRIO LOGADO
    // ==========================================

    private Usuario obterUsuarioLogado() {

        Object principal = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        if (principal instanceof Usuario) {
            return (Usuario) principal;
        }

        if (principal instanceof String) {
            return (Usuario) usuarioRepository
                    .findByEmail((String) principal);
        }

        return null;
    }

    // ==========================================
    // LISTAR SOMENTE PROPRIEDADES ATIVAS
    // ==========================================

    public List<Propriedade> listarPropriedade() {

        Usuario usuarioLogado = obterUsuarioLogado();

        if (usuarioLogado == null) {
            return Collections.emptyList();
        }

        if (usuarioLogado.getRole() == UserRole.PRODUTOR) {

            if (usuarioLogado.getProprietario() == null) {
                return Collections.emptyList();
            }

            return propriedadeRepository
                    .findAllByProprietarioAndAtivoTrue(
                            usuarioLogado.getProprietario()
                    );
        }

        // ADMIN e TECNICO
        return propriedadeRepository.findByAtivoTrue();
    }

    // ==========================================
    // BUSCAR PROPRIEDADE POR ID
    // ==========================================

    public Propriedade buscarPorId(Long id) {

        Propriedade propriedade = buscarPorIdIncluindoInativas(id);

        if (!Boolean.TRUE.equals(propriedade.getAtivo())) {
            throw new EntityNotFoundException(
                    "Propriedade desativada."
            );
        }

        return propriedade;
    }

    // Busca interna que permite encontrar inativas
    private Propriedade buscarPorIdIncluindoInativas(Long id) {

        Propriedade propriedade = propriedadeRepository
                .findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Propriedade não encontrada com ID: " + id
                        )
                );

        Usuario usuarioLogado = obterUsuarioLogado();

        if (usuarioLogado == null) {
            throw new AccessDeniedException(
                    "Usuário não autenticado."
            );
        }

        if (usuarioLogado.getRole() == UserRole.PRODUTOR) {

            if (usuarioLogado.getProprietario() == null ||
                    !propriedade.getProprietario().getId()
                            .equals(usuarioLogado.getProprietario().getId())) {

                throw new AccessDeniedException(
                        "Você não tem permissão para acessar esta propriedade."
                );
            }
        }

        return propriedade;
    }

    // ==========================================
    // CADASTRAR PROPRIEDADE
    // ==========================================

    @Transactional
    public Propriedade salvarPropriedade(Propriedade propriedade) {

        validarCamposObrigatorios(propriedade);

        if (propriedade.getProprietario() == null ||
                propriedade.getProprietario().getId() == null) {

            throw new IllegalArgumentException(
                    "É obrigatório informar o proprietário da propriedade."
            );
        }

        Long idProprietario = propriedade.getProprietario().getId();

        Proprietario proprietarioCompleto = proprietarioRepository
                .findById(idProprietario)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Proprietário não encontrado com ID: " + idProprietario
                        )
                );

        propriedade.setProprietario(proprietarioCompleto);

        if (propriedadeRepository.existsByNomeAndProprietarioId(
                propriedade.getNome(), idProprietario)) {

            throw new IllegalArgumentException(
                    "Este proprietário já possui uma propriedade chamada '" +
                            propriedade.getNome() + "'."
            );
        }

        // Toda propriedade nova começa ativa
        propriedade.setAtivo(true);

        return propriedadeRepository.save(propriedade);
    }

    // ==========================================
    // ATUALIZAR PROPRIEDADE
    // ==========================================

    @Transactional
    public Propriedade atualizarPropriedade(
            Long id,
            Propriedade propriedadeAtualizada) {

        Propriedade propriedadeExistente = buscarPorId(id);

        validarCamposObrigatorios(propriedadeAtualizada);

        if (propriedadeAtualizada.getProprietario() != null) {

            validarProprietario(propriedadeAtualizada);

            propriedadeExistente.setProprietario(
                    propriedadeAtualizada.getProprietario()
            );
        }

        Long idProprietario =
                (propriedadeAtualizada.getProprietario() != null)
                        ? propriedadeAtualizada.getProprietario().getId()
                        : propriedadeExistente.getProprietario().getId();

        boolean nomeJaExiste = propriedadeRepository
                .existsByNomeAndProprietarioIdAndIdNot(
                        propriedadeAtualizada.getNome(),
                        idProprietario,
                        id
                );

        if (nomeJaExiste) {
            throw new IllegalArgumentException(
                    "Este proprietário já possui outra propriedade com este nome."
            );
        }

        propriedadeExistente.setNome(
                propriedadeAtualizada.getNome()
        );

        propriedadeExistente.setLocalizacao(
                propriedadeAtualizada.getLocalizacao()
        );

        return propriedadeRepository.save(propriedadeExistente);
    }

    // ==========================================
    // DESATIVAR PROPRIEDADE
    // ==========================================

    @Transactional
    public void desativarPropriedade(Long id) {

        Propriedade propriedade =
                buscarPorIdIncluindoInativas(id);

        propriedade.setAtivo(false);

        propriedadeRepository.save(propriedade);
    }

    // ==========================================
    // REATIVAR PROPRIEDADE
    // ==========================================

    @Transactional
    public void reativarPropriedade(Long id) {

        Propriedade propriedade =
                buscarPorIdIncluindoInativas(id);

        propriedade.setAtivo(true);

        propriedadeRepository.save(propriedade);
    }

    // ==========================================
    // EXCLUIR PROPRIEDADE DEFINITIVAMENTE
    // ==========================================

    @Transactional
    public void deletarPropriedade(Long id) {

        Propriedade propriedade = buscarPorId(id);

        propriedadeRepository.delete(propriedade);
    }

    // ==========================================
    // VALIDAÇÕES
    // ==========================================

    private void validarCamposObrigatorios(Propriedade p) {

        if (p.getNome() == null ||
                p.getNome().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "O nome da propriedade é obrigatório."
            );
        }

        if (p.getLocalizacao() == null ||
                p.getLocalizacao().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "A localização é obrigatória."
            );
        }
    }

    private void validarProprietario(Propriedade p) {

        if (p.getProprietario() == null ||
                p.getProprietario().getId() == null) {

            throw new IllegalArgumentException(
                    "É obrigatório informar o proprietário da propriedade."
            );
        }

        if (!proprietarioRepository.existsById(
                p.getProprietario().getId())) {

            throw new EntityNotFoundException(
                    "O proprietário informado não existe."
            );
        }
    }


    public List<Propriedade> listarPropriedadesDesativadas() {
        return propriedadeRepository.findByAtivoFalse();
    }

}

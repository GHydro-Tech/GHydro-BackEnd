
package com.ghydrobackend.ghydro.controller;

import java.util.List;
import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ghydrobackend.ghydro.model.DispositivoIrrigacao;
import com.ghydrobackend.ghydro.model.HistoricoStatusDispositivo;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.service.DispositivoIrrigacaoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("dispositivoIrrigacao")
@CrossOrigin("*")
@RequiredArgsConstructor 
public class DispositivoIrrigacaoController {

    private final DispositivoIrrigacaoService dispositivoIrrigacaoService;

    // ========================================
    // CADASTRAR DISPOSITIVO
    // ========================================

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public DispositivoIrrigacao salvarDispositivoIrrigacao(
            @RequestBody DispositivoIrrigacao dispositivoIrrigacao) {

        return dispositivoIrrigacaoService
                .salvarDispositivoIrrigacao(dispositivoIrrigacao);
    }

    // ========================================
    // LISTAR TODOS
    // ========================================

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<DispositivoIrrigacao> listarDispositivoIrrigacao() {

        return dispositivoIrrigacaoService
                .listarDispositivoIrrigacao();
    }

    // ========================================
    // BUSCAR POR ID
    // ========================================

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public DispositivoIrrigacao buscarPorId(@PathVariable Long id) {

        return dispositivoIrrigacaoService.buscarPorId(id);
    }

    // ========================================
    // LISTAR POR SETOR
    // ========================================

    @GetMapping("/setor/{setorId}")
    @PreAuthorize("isAuthenticated()")
    public List<DispositivoIrrigacao> listarPorSetor(
            @PathVariable Long setorId) {

        return dispositivoIrrigacaoService.listarPorSetor(setorId);
    }

    // ========================================
    // BUSCAR DISPOSITIVO ATIVO DO SETOR
    // ========================================

    @GetMapping("/setor/{setorId}/ativo")
    @PreAuthorize("isAuthenticated()")
    public DispositivoIrrigacao buscarAtivoPorSetor(
            @PathVariable Long setorId) {

        return dispositivoIrrigacaoService.buscarAtivoPorSetor(setorId);
    }

    // ========================================
    // ATUALIZAR DISPOSITIVO
    // ========================================

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public DispositivoIrrigacao atualizarDispositivoIrrigacao(
            @PathVariable Long id,
            @RequestBody DispositivoIrrigacao dispositivoIrrigacao) {

        return dispositivoIrrigacaoService
                .atualizarDispositivoIrrigacao(
                        id,
                        dispositivoIrrigacao
                );
    }

    // ========================================
    // DESATIVAR DISPOSITIVO
    // ========================================

    @PatchMapping("/{id}/desativar")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public DispositivoIrrigacao desativarDispositivo(
            @PathVariable Long id,
            @RequestBody Map<String, String> dados,
            @AuthenticationPrincipal Usuario usuarioLogado) {

        String motivo = dados.get("motivo");

        return dispositivoIrrigacaoService.desativarDispositivo(
                id,
                motivo,
                usuarioLogado
        );
    }

    // ========================================
    // REATIVAR DISPOSITIVO
    // ========================================

    @PatchMapping("/{id}/reativar")
    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    public DispositivoIrrigacao reativarDispositivo(
            @PathVariable Long id,
            @RequestBody Map<String, String> dados,
            @AuthenticationPrincipal Usuario usuarioLogado) {

        String motivo = dados.get("motivo");

        return dispositivoIrrigacaoService.reativarDispositivo(
                id,
                motivo,
                usuarioLogado
        );
    }

    // ========================================
    // HISTÓRICO DE ALTERAÇÕES
    // ========================================

    @GetMapping("/{id}/historico")
    @PreAuthorize("isAuthenticated()")
    public List<HistoricoStatusDispositivo> listarHistorico(
            @PathVariable Long id) {

        return dispositivoIrrigacaoService.listarHistorico(id);
    }

    // A exclusão física foi removida.
    // Os dispositivos serão desativados para preservar
    // os registros históricos de irrigação.
}

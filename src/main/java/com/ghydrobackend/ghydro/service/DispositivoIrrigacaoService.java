
package com.ghydrobackend.ghydro.service;

import com.ghydrobackend.ghydro.model.DispositivoIrrigacao;
import com.ghydrobackend.ghydro.model.HistoricoStatusDispositivo;
import com.ghydrobackend.ghydro.model.Setor;
import com.ghydrobackend.ghydro.model.Usuario;

import com.ghydrobackend.ghydro.repository.DispositivoIrrigacaoRepository;
import com.ghydrobackend.ghydro.repository.HistoricoStatusDispositivoRepository;
import com.ghydrobackend.ghydro.repository.SetorRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DispositivoIrrigacaoService {

    @Autowired
    private DispositivoIrrigacaoRepository dispositivoRepository;

    @Autowired
    private HistoricoStatusDispositivoRepository historicoRepository;

    @Autowired
    private SetorRepository setorRepository;

    @Autowired
    private PropriedadeService propriedadeService;

    // ========================================
    // LISTAGEM
    // ========================================

    public List<DispositivoIrrigacao> listarDispositivoIrrigacao() {
        return dispositivoRepository.findAll();
    }

    public List<DispositivoIrrigacao> listarPorSetor(Long setorId) {

        if (!setorRepository.existsById(setorId)) {
            throw new EntityNotFoundException(
                    "Setor não encontrado com ID: " + setorId
            );
        }

        return dispositivoRepository.findAllBySetorId(setorId);
    }

    public DispositivoIrrigacao buscarPorId(Long id) {

        DispositivoIrrigacao dispositivo = dispositivoRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Dispositivo não encontrado com o ID: " + id
                ));

        validarAcessoSetor(dispositivo.getSetor());

        return dispositivo;
    }

    public DispositivoIrrigacao buscarAtivoPorSetor(Long setorId) {
        return dispositivoRepository.findBySetorIdAndAtivoTrue(setorId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Nenhum dispositivo ativo encontrado no setor: " + setorId
                ));
    }

    // ========================================
    // CADASTRAR DISPOSITIVO
    // ========================================

    @Transactional
    public DispositivoIrrigacao salvarDispositivoIrrigacao(
            DispositivoIrrigacao dispositivo) {

        validarCamposObrigatorios(dispositivo);
        validarFisica(dispositivo);

        carregarSetor(dispositivo);

        Long setorId = dispositivo.getSetor().getId();

        // Um setor pode ter apenas um dispositivo ativo.
        if (dispositivoRepository.existsBySetorIdAndAtivoTrue(setorId)) {
            throw new IllegalArgumentException(
                    "Este setor já possui um dispositivo ativo. " +
                            "Desative o equipamento atual antes de cadastrar outro."
            );
        }

        // Mantém a validação de nome duplicado
        if (dispositivoRepository.existsByNomeAndSetorId(
                dispositivo.getNome(), setorId)) {

            throw new IllegalArgumentException(
                    "Já existe um dispositivo chamado '" +
                            dispositivo.getNome() + "' neste setor."
            );
        }

        // O cadastro sempre começa ativo.
        // O frontend não pode definir um status diferente.
        dispositivo.setId(null);
        dispositivo.setAtivo(true);

        return dispositivoRepository.save(dispositivo);
    }

    // ========================================
    // ATUALIZAR DISPOSITIVO
    // ========================================

    @Transactional
    public DispositivoIrrigacao atualizarDispositivoIrrigacao(
            Long id,
            DispositivoIrrigacao dispositivoAtualizado) {

        DispositivoIrrigacao dispositivoExistente = buscarPorId(id);

        validarCamposObrigatorios(dispositivoAtualizado);
        validarFisica(dispositivoAtualizado);

        // Impede mover o equipamento para outro setor,
        // preservando a associação com seu histórico.
        if (dispositivoAtualizado.getSetor() != null
                && dispositivoAtualizado.getSetor().getId() != null
                && !dispositivoAtualizado.getSetor().getId()
                .equals(dispositivoExistente.getSetor().getId())) {

            throw new IllegalArgumentException(
                    "Não é permitido alterar o setor de um dispositivo. " +
                            "Desative o equipamento e cadastre outro no setor desejado."
            );
        }

        // Validação de nome duplicado na atualização
        boolean nomeJaExiste =
                dispositivoRepository.existsByNomeAndSetorIdAndIdNot(
                        dispositivoAtualizado.getNome(),
                        dispositivoExistente.getSetor().getId(),
                        id
                );

        if (nomeJaExiste) {
            throw new IllegalArgumentException(
                    "Já existe outro dispositivo com este nome neste setor."
            );
        }

        // Atualiza somente os dados de configuração
        dispositivoExistente.setNome(dispositivoAtualizado.getNome());
        dispositivoExistente.setTipoDispositivo(
                dispositivoAtualizado.getTipoDispositivo()
        );
        dispositivoExistente.setEficienciaIrrigacao(
                dispositivoAtualizado.getEficienciaIrrigacao()
        );
        dispositivoExistente.setVazaoNominal(
                dispositivoAtualizado.getVazaoNominal()
        );
        dispositivoExistente.setPotenciaMotor(
                dispositivoAtualizado.getPotenciaMotor()
        );

        // Não altera o campo ativo.
        // Ativação e desativação possuem métodos próprios.

        return dispositivoRepository.save(dispositivoExistente);
    }

    // ========================================
    // DESATIVAR DISPOSITIVO
    // ========================================

    @Transactional
    public DispositivoIrrigacao desativarDispositivo(
            Long id,
            String motivo,
            Usuario usuarioResponsavel) {

        validarMotivo(motivo);
        validarUsuario(usuarioResponsavel);

        DispositivoIrrigacao dispositivo = buscarPorId(id);

        if (!Boolean.TRUE.equals(dispositivo.getAtivo())) {
            throw new IllegalArgumentException(
                    "Este dispositivo já está desativado."
            );
        }

        // Altera o status
        dispositivo.setAtivo(false);

        dispositivoRepository.save(dispositivo);

        // Registra o histórico
        registrarHistorico(
                dispositivo,
                true,
                false,
                motivo,
                usuarioResponsavel
        );

        return dispositivo;
    }

    // ========================================
    // REATIVAR DISPOSITIVO
    // ========================================

    @Transactional
    public DispositivoIrrigacao reativarDispositivo(
            Long id,
            String motivo,
            Usuario usuarioResponsavel) {

        validarMotivo(motivo);
        validarUsuario(usuarioResponsavel);

        DispositivoIrrigacao dispositivo = buscarPorId(id);

        if (Boolean.TRUE.equals(dispositivo.getAtivo())) {
            throw new IllegalArgumentException(
                    "Este dispositivo já está ativo."
            );
        }

        Long setorId = dispositivo.getSetor().getId();

        // Não permite reativar caso exista outro ativo
        if (dispositivoRepository.existsBySetorIdAndAtivoTrue(setorId)) {
            throw new IllegalArgumentException(
                    "Não é possível reativar este dispositivo. " +
                            "O setor já possui outro equipamento ativo."
            );
        }

        dispositivo.setAtivo(true);

        dispositivoRepository.save(dispositivo);

        registrarHistorico(
                dispositivo,
                false,
                true,
                motivo,
                usuarioResponsavel
        );

        return dispositivo;
    }

    // ========================================
    // CONSULTAR HISTÓRICO
    // ========================================

    public List<HistoricoStatusDispositivo> listarHistorico(
            Long dispositivoId) {

        // Garante que o dispositivo existe
        buscarPorId(dispositivoId);

        return historicoRepository
                .findAllByDispositivoIdOrderByDataAlteracaoDesc(
                        dispositivoId
                );
    }

    // ========================================
    // EXCLUSÃO FÍSICA BLOQUEADA
    // ========================================

    public void deletarDispositivoIrrigacao(Long id) {

        buscarPorId(id);

        throw new IllegalArgumentException(
                "A exclusão definitiva de dispositivos não é permitida. " +
                        "Utilize a desativação para preservar o histórico."
        );
    }

    // ========================================
    // MÉTODOS AUXILIARES
    // ========================================

    private void registrarHistorico(
            DispositivoIrrigacao dispositivo,
            Boolean statusAnterior,
            Boolean statusNovo,
            String motivo,
            Usuario usuario) {

        HistoricoStatusDispositivo historico =
                new HistoricoStatusDispositivo();

        historico.setDispositivo(dispositivo);
        historico.setStatusAnterior(statusAnterior);
        historico.setStatusNovo(statusNovo);
        historico.setMotivo(motivo.trim());
        historico.setDataAlteracao(LocalDateTime.now());
        historico.setUsuario(usuario);

        historicoRepository.save(historico);
    }

    private void validarMotivo(String motivo) {

        if (motivo == null || motivo.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "É obrigatório informar o motivo da alteração."
            );
        }

        if (motivo.trim().length() > 500) {
            throw new IllegalArgumentException(
                    "O motivo deve ter no máximo 500 caracteres."
            );
        }
    }

    private void validarUsuario(Usuario usuario) {

        if (usuario == null || usuario.getId() == null) {
            throw new IllegalArgumentException(
                    "Não foi possível identificar o usuário responsável."
            );
        }
    }

    private void validarCamposObrigatorios(
            DispositivoIrrigacao d) {

        if (d.getNome() == null || d.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "O nome do dispositivo é obrigatório."
            );
        }

        if (d.getTipoDispositivo() == null) {
            throw new IllegalArgumentException(
                    "O tipo do dispositivo é obrigatório."
            );
        }
    }

    private void validarFisica(DispositivoIrrigacao d) {

        // Eficiência: 0 a 100%
        if (d.getEficienciaIrrigacao() != null) {

            if (d.getEficienciaIrrigacao() <= 0
                    || d.getEficienciaIrrigacao() > 100) {

                throw new IllegalArgumentException(
                        "A eficiência deve ser maior que 0 " +
                                "e menor ou igual a 100."
                );
            }
        }

        // Vazão nominal positiva
        if (d.getVazaoNominal() != null
                && d.getVazaoNominal() <= 0) {

            throw new IllegalArgumentException(
                    "A vazão nominal deve ser maior que zero."
            );
        }

        // Potência positiva
        if (d.getPotenciaMotor() != null
                && d.getPotenciaMotor() <= 0) {

            throw new IllegalArgumentException(
                    "A potência do motor deve ser maior que zero."
            );
        }
    }

    private void carregarSetor(DispositivoIrrigacao d) {

        if (d.getSetor() == null
                || d.getSetor().getId() == null) {

            throw new IllegalArgumentException(
                    "É obrigatório vincular o dispositivo a um Setor."
            );
        }

        Setor setorCompleto = setorRepository
                .findById(d.getSetor().getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "O Setor informado não existe."
                ));
        validarAcessoSetor(setorCompleto);
        d.setSetor(setorCompleto);
    }

    private void validarAcessoSetor(Setor setor) {

        if (setor == null || setor.getPropriedade() == null) {
            throw new IllegalArgumentException(
                    "O setor não possui uma propriedade válida."
            );
        }

        propriedadeService.buscarPorId(
                setor.getPropriedade().getId()
        );
    }
}


package com.ghydrobackend.ghydro.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ghydrobackend.ghydro.dto.RegistroIrrigacaoRequestDTO;
import com.ghydrobackend.ghydro.model.ConfiguracaoCusto;
import com.ghydrobackend.ghydro.model.DispositivoIrrigacao;
import com.ghydrobackend.ghydro.model.RegistroIrrigacao;
import com.ghydrobackend.ghydro.model.Setor;

import com.ghydrobackend.ghydro.repository.ConfiguracaoCustoRepository;
import com.ghydrobackend.ghydro.repository.DispositivoIrrigacaoRepository;
import com.ghydrobackend.ghydro.repository.RegistroIrrigacaoRepository;

@Service
public class RegistroIrrigacaoService {

    @Autowired
    private RegistroIrrigacaoRepository registroRepository;

    @Autowired
    private SetorService setorService;

    @Autowired
    private PropriedadeService propriedadeService;

    @Autowired
    private DispositivoIrrigacaoRepository dispositivoRepository;

    @Autowired
    private ConfiguracaoCustoRepository custoRepository;

    // ==========================================
    // REGISTRAR IRRIGAÇÃO
    // ==========================================

    @Transactional
    public RegistroIrrigacao registrar(
            RegistroIrrigacaoRequestDTO request) {

        if (request == null ||
                request.setorId() == null ||
                request.dataIrrigacao() == null ||
                request.duracaoMinutos() == null) {

            throw new IllegalArgumentException(
                    "Setor, data e duração são obrigatórios."
            );
        }

        if (request.duracaoMinutos() <= 0) {
            throw new IllegalArgumentException(
                    "A duração deve ser maior que zero."
            );
        }

        if (request.dataIrrigacao().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "A data da irrigação não pode ser futura."
            );
        }

        // Busca setor e valida acesso do usuário
        Setor setor = setorService.buscarPorId(
                request.setorId()
        );

        // Busca o dispositivo ativo do setor
        DispositivoIrrigacao dispositivo =
                dispositivoRepository
                        .findBySetorIdAndAtivoTrue(setor.getId())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Este setor não possui dispositivo de irrigação ativo."
                                )
                        );

        if (dispositivo.getVazaoNominal() == null ||
                dispositivo.getPotenciaMotor() == null ||
                !Double.isFinite(dispositivo.getVazaoNominal()) ||
                !Double.isFinite(dispositivo.getPotenciaMotor()) ||
                dispositivo.getVazaoNominal() <= 0 ||
                dispositivo.getPotenciaMotor() <= 0) {

            throw new IllegalArgumentException(
                    "O dispositivo possui vazão ou potência inválida."
            );
        }

        // Busca custos da propriedade
        ConfiguracaoCusto configuracao = custoRepository
                .findByPropriedadeId(
                        setor.getPropriedade().getId()
                );

        if (configuracao == null) {
            throw new IllegalArgumentException(
                    "Configure os custos de água e energia da propriedade."
            );
        }

        if (configuracao.getCustoM3Agua() == null ||
                configuracao.getCustoKWh() == null ||
                !Double.isFinite(configuracao.getCustoM3Agua()) ||
                !Double.isFinite(configuracao.getCustoKWh()) ||
                configuracao.getCustoM3Agua() < 0 ||
                configuracao.getCustoKWh() < 0) {

            throw new IllegalArgumentException(
                    "As tarifas de água e energia são inválidas."
            );
        }

        // ==========================================
        // CÁLCULOS
        // ==========================================

        BigDecimal horas = BigDecimal
                .valueOf(request.duracaoMinutos())
                .divide(
                        BigDecimal.valueOf(60),
                        10,
                        RoundingMode.HALF_UP
                );

        BigDecimal vazao = BigDecimal.valueOf(
                dispositivo.getVazaoNominal()
        );

        BigDecimal potencia = BigDecimal.valueOf(
                dispositivo.getPotenciaMotor()
        );

        BigDecimal volumeAgua = vazao.multiply(horas);

        BigDecimal consumoEnergia = potencia.multiply(horas);

        BigDecimal tarifaAgua = BigDecimal.valueOf(
                configuracao.getCustoM3Agua()
        );

        BigDecimal tarifaEnergia = BigDecimal.valueOf(
                configuracao.getCustoKWh()
        );

        BigDecimal custoAgua = volumeAgua
                .multiply(tarifaAgua)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal custoEnergia = consumoEnergia
                .multiply(tarifaEnergia)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal custoTotal = custoAgua.add(custoEnergia);

        // ==========================================
        // SALVAR REGISTRO
        // ==========================================

        RegistroIrrigacao registro = new RegistroIrrigacao();

        registro.setSetor(setor);
        registro.setDispositivo(dispositivo);

        registro.setDataIrrigacao(
                request.dataIrrigacao()
        );

        registro.setDuracaoMinutos(
                request.duracaoMinutos()
        );

        registro.setVazaoUtilizada(
                dispositivo.getVazaoNominal()
        );

        registro.setPotenciaUtilizada(
                dispositivo.getPotenciaMotor()
        );

        registro.setVolumeAgua(
                volumeAgua.doubleValue()
        );

        registro.setConsumoEnergia(
                consumoEnergia.doubleValue()
        );

        registro.setTarifaAgua(tarifaAgua);
        registro.setTarifaEnergia(tarifaEnergia);

        registro.setCustoAgua(custoAgua);
        registro.setCustoEnergia(custoEnergia);
        registro.setCustoTotal(custoTotal);

        return registroRepository.save(registro);
    }

    // ==========================================
    // LISTAR IRRIGAÇÕES POR SETOR
    // ==========================================

    @Transactional(readOnly = true)
    public List<RegistroIrrigacao> listarPorSetor(Long setorId) {

        setorService.buscarPorId(setorId);

        return registroRepository
                .findAllBySetorIdOrderByDataIrrigacaoDesc(
                        setorId
                );
    }

    // ==========================================
    // LISTAR IRRIGAÇÕES POR PROPRIEDADE
    // ==========================================

    @Transactional(readOnly = true)
    public List<RegistroIrrigacao> listarPorPropriedade(
            Long propriedadeId) {

        propriedadeService.buscarPorId(propriedadeId);

        return registroRepository
                .findAllBySetorPropriedadeIdOrderByDataIrrigacaoDesc(
                        propriedadeId
                );
    }
}


package com.ghydrobackend.ghydro.service;

import com.ghydrobackend.ghydro.dto.RecomendacaoIrrigacaoDTO;
import com.ghydrobackend.ghydro.model.Cultura;
import com.ghydrobackend.ghydro.model.LeituraSensor;
import com.ghydrobackend.ghydro.model.Plantio;
import com.ghydrobackend.ghydro.model.Sensor;
import com.ghydrobackend.ghydro.model.Setor;

import com.ghydrobackend.ghydro.model.enums.StatusSensor;
import com.ghydrobackend.ghydro.model.enums.TipoSensor;
import com.ghydrobackend.ghydro.model.enums.UnidadeMedida;

import com.ghydrobackend.ghydro.repository.LeituraSensorRepository;
import com.ghydrobackend.ghydro.repository.SensorRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class RecomendacaoIrrigacaoService {

    @Autowired
    private SetorService setorService;

    @Autowired
    private PlantioService plantioService;

    @Autowired
    private SensorRepository sensorRepository;

    @Autowired
    private LeituraSensorRepository leituraSensorRepository;

    // ==========================================
    // LISTAR ANÁLISES POR PROPRIEDADE
    // ==========================================

    @Transactional(readOnly = true)
    public List<RecomendacaoIrrigacaoDTO> listarPorPropriedade(
            Long propriedadeId) {

        // Valida o acesso à propriedade
        List<Setor> setores =
                setorService.listarPorPropriedade(propriedadeId);

        List<RecomendacaoIrrigacaoDTO> resultado =
                new ArrayList<>();

        for (Setor setor : setores) {
            resultado.add(analisarSetor(setor));
        }

        return resultado;
    }

    // ==========================================
    // ANALISAR UM SETOR
    // ==========================================

    private RecomendacaoIrrigacaoDTO analisarSetor(Setor setor) {

        RecomendacaoIrrigacaoDTO dto =
                new RecomendacaoIrrigacaoDTO();

        dto.setSetorId(setor.getId());
        dto.setSetorNome(setor.getNome());

        dto.setPropriedadeId(
                setor.getPropriedade().getId()
        );

        dto.setPropriedadeNome(
                setor.getPropriedade().getNome()
        );

        // Inicializa a contagem
        dto.setTotalSensores(0);
        dto.setSensoresUtilizados(0);

        // ==========================================
        // 1. IDENTIFICAR PLANTIO ATIVO
        // ==========================================

        List<Plantio> plantios =
                plantioService.listarPlantiosAtivosPorSetor(
                        setor.getId()
                );

        if (plantios.isEmpty()) {
            return definirSituacao(
                    dto,
                    "SEM_PLANTIO",
                    "Este setor não possui plantio em andamento."
            );
        }

        if (plantios.size() > 1) {
            return definirSituacao(
                    dto,
                    "MULTIPLOS_PLANTIOS",
                    "Este setor possui mais de um plantio em andamento."
            );
        }

        Plantio plantio = plantios.get(0);
        Cultura cultura = plantio.getCultura();

        dto.setPlantioId(plantio.getId());
        dto.setCulturaNome(cultura.getNomePopular());

        dto.setUmidadeMinima(cultura.getUmidadeMinima());
        dto.setUmidadeMaxima(cultura.getUmidadeMaxima());

        if (cultura.getUmidadeMinima() == null ||
                cultura.getUmidadeMaxima() == null) {

            return definirSituacao(
                    dto,
                    "SEM_LIMITES",
                    "A cultura não possui limites de umidade configurados."
            );
        }

        // ==========================================
        // 2. BUSCAR SENSORES DE UMIDADE
        // ==========================================

        List<Sensor> sensores =
                sensorRepository
                        .findAllBySetorIdAndSetorPropriedadeAtivoTrue(
                                setor.getId()
                        );

        List<Sensor> sensoresUmidade = sensores.stream()
                .filter(sensor ->
                        sensor.getTipos() != null &&
                                sensor.getTipos().contains(TipoSensor.UMIDADE)
                )
                .filter(sensor ->
                        sensor.getStatus() == StatusSensor.ATIVO ||
                                sensor.getStatus() == StatusSensor.SEM_RESPOSTA
                )
                .toList();

        dto.setTotalSensores(sensoresUmidade.size());

        if (sensoresUmidade.isEmpty()) {
            return definirSituacao(
                    dto,
                    "SEM_SENSOR",
                    "Este setor não possui sensor de umidade."
            );
        }

        // ==========================================
        // 3. CALCULAR MÉDIA DAS LEITURAS VÁLIDAS
        // ==========================================

        double somaUmidades = 0;

        double menorUmidade =
                Double.POSITIVE_INFINITY;

        double maiorUmidade =
                Double.NEGATIVE_INFINITY;

        int quantidadeValidos = 0;

        Long unicoSensorId = null;

        LocalDateTime leituraMaisRecente = null;

        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime limite = agora.minusHours(6);

        for (Sensor sensor : sensoresUmidade) {

            // Ignora sensores indisponíveis
            if (sensor.getStatus() != StatusSensor.ATIVO) {
                continue;
            }

            // Busca a última leitura percentual
            Optional<LeituraSensor> ultimaLeitura =
                    leituraSensorRepository
                            .findFirstBySensorIdAndUnidadeMedidaOrderByTimestampDesc(
                                    sensor.getId(),
                                    UnidadeMedida.PORCENTAGEM
                            );

            if (ultimaLeitura.isEmpty()) {
                continue;
            }

            LeituraSensor leitura = ultimaLeitura.get();

            LocalDateTime dataLeitura =
                    leitura.getTimestamp();

            // Verifica se a leitura é recente
            if (dataLeitura == null ||
                    dataLeitura.isBefore(limite) ||
                    dataLeitura.isAfter(agora)) {

                continue;
            }

            double umidade = leitura.getValorTratado();

            // Valida o percentual
            if (!Double.isFinite(umidade) ||
                    umidade < 0 ||
                    umidade > 100) {

                continue;
            }

            // Soma a leitura válida
            somaUmidades += umidade;
            quantidadeValidos++;

            // Guarda o menor e maior valor
            menorUmidade = Math.min(
                    menorUmidade,
                    umidade
            );

            maiorUmidade = Math.max(
                    maiorUmidade,
                    umidade
            );

            // Identifica o sensor participante
            unicoSensorId = sensor.getId();

            // Guarda a leitura mais recente
            if (leituraMaisRecente == null ||
                    dataLeitura.isAfter(leituraMaisRecente)) {

                leituraMaisRecente = dataLeitura;
            }
        }

        dto.setSensoresUtilizados(quantidadeValidos);

        // ==========================================
        // 4. VERIFICAR SE EXISTEM DADOS VÁLIDOS
        // ==========================================

        if (quantidadeValidos == 0) {
            return definirSituacao(
                    dto,
                    "DADOS_INSUFICIENTES",
                    "Nenhum sensor de umidade possui leitura válida nas últimas 6 horas."
            );
        }

        // ==========================================
        // 5. CALCULAR MÉDIA
        // ==========================================

        double mediaUmidade =
                somaUmidades / quantidadeValidos;

        dto.setUmidadeAtual(mediaUmidade);

        dto.setUmidadeMinimaRegistrada(
                menorUmidade
        );

        dto.setUmidadeMaximaRegistrada(
                maiorUmidade
        );

        dto.setDataUltimaLeitura(
                leituraMaisRecente
        );

        // Informa o ID quando somente um sensor
        // foi utilizado no cálculo
        if (quantidadeValidos == 1) {
            dto.setSensorId(unicoSensorId);
        }

        // ==========================================
        // 6. OBSERVAÇÕES DA ANÁLISE
        // ==========================================

        String observacaoCobertura = "";

        if (quantidadeValidos < sensoresUmidade.size()) {

            observacaoCobertura =
                    " Atenção: apenas " +
                            quantidadeValidos +
                            " de " +
                            sensoresUmidade.size() +
                            " sensores possuem dados válidos.";
        }

        String observacaoVariacao = "";

        if (menorUmidade < cultura.getUmidadeMinima() &&
                mediaUmidade >= cultura.getUmidadeMinima()) {

            observacaoVariacao =
                    " Atenção: pelo menos um ponto do setor está abaixo do limite mínimo.";
        }

        if (maiorUmidade > cultura.getUmidadeMaxima() &&
                mediaUmidade <= cultura.getUmidadeMaxima()) {

            observacaoVariacao +=
                    " Atenção: pelo menos um ponto do setor está acima do limite máximo.";
        }

        // ==========================================
        // 7. CLASSIFICAR A UMIDADE
        // ==========================================

        if (mediaUmidade < cultura.getUmidadeMinima()) {

            return definirSituacao(
                    dto,
                    "UMIDADE_BAIXA",
                    "A umidade média está abaixo do limite mínimo configurado para a cultura."
                            + observacaoVariacao
                            + observacaoCobertura
            );
        }

        if (mediaUmidade > cultura.getUmidadeMaxima()) {

            return definirSituacao(
                    dto,
                    "UMIDADE_ELEVADA",
                    "A umidade média está acima do limite máximo configurado para a cultura."
                            + observacaoVariacao
                            + observacaoCobertura
            );
        }

        return definirSituacao(
                dto,
                "UMIDADE_ADEQUADA",
                "A umidade média está dentro da faixa configurada para a cultura."
                        + observacaoVariacao
                        + observacaoCobertura
        );
    }

    // ==========================================
    // DEFINIR RESULTADO DA ANÁLISE
    // ==========================================

    private RecomendacaoIrrigacaoDTO definirSituacao(
            RecomendacaoIrrigacaoDTO dto,
            String situacao,
            String mensagem) {

        dto.setSituacao(situacao);
        dto.setMensagem(mensagem);

        return dto;
    }
}

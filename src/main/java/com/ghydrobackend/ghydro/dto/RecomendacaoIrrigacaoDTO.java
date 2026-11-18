
package com.ghydrobackend.ghydro.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RecomendacaoIrrigacaoDTO {

    // Identificação do setor
    private Long setorId;
    private String setorNome;

    // Identificação da propriedade
    private Long propriedadeId;
    private String propriedadeNome;

    // Cultura e plantio
    private Long plantioId;
    private String culturaNome;

    // Limites de umidade da cultura
    private Double umidadeMinima;
    private Double umidadeMaxima;

    // Sensor e leitura
    // sensorId será preenchido quando apenas
    // um sensor participar da média
    private Long sensorId;

    // Média de umidade dos sensores válidos
    private Double umidadeAtual;

    // Data da leitura mais recente utilizada
    private LocalDateTime dataUltimaLeitura;

    // Quantidade total de sensores de umidade
    private Integer totalSensores;

    // Quantidade utilizada no cálculo
    private Integer sensoresUtilizados;

    // Menor e maior leitura válida do setor
    private Double umidadeMinimaRegistrada;
    private Double umidadeMaximaRegistrada;

    // Resultado da análise
    private String situacao;
    private String mensagem;
}


package com.ghydrobackend.ghydro.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "registro_irrigacao")
public class RegistroIrrigacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Setor que recebeu a irrigação
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "setor_id", nullable = false)
    private Setor setor;

    // Dispositivo utilizado
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dispositivo_id", nullable = false)
    private DispositivoIrrigacao dispositivo;

    // Data e hora da irrigação
    @Column(name = "data_irrigacao", nullable = false)
    private LocalDateTime dataIrrigacao;

    // Duração total em minutos
    @Column(name = "duracao_minutos", nullable = false)
    private Integer duracaoMinutos;

    // Dados do dispositivo no momento da irrigação
    @Column(name = "vazao_utilizada", nullable = false)
    private Double vazaoUtilizada;

    @Column(name = "potencia_utilizada", nullable = false)
    private Double potenciaUtilizada;

    // Consumo estimado
    @Column(name = "volume_agua", nullable = false)
    private Double volumeAgua;

    @Column(name = "consumo_energia", nullable = false)
    private Double consumoEnergia;

    // Tarifas utilizadas no cálculo
    @Column(name = "tarifa_agua", precision = 12, scale = 4)
    private BigDecimal tarifaAgua;

    @Column(name = "tarifa_energia", precision = 12, scale = 4)
    private BigDecimal tarifaEnergia;

    // Custos estimados
    @Column(name = "custo_agua", precision = 14, scale = 2)
    private BigDecimal custoAgua;

    @Column(name = "custo_energia", precision = 14, scale = 2)
    private BigDecimal custoEnergia;

    @Column(name = "custo_total", precision = 14, scale = 2)
    private BigDecimal custoTotal;
}

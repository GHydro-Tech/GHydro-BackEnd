package com.ghydrobackend.ghydro.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "historico_status_dispositivo")
public class HistoricoStatusDispositivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Dispositivo que sofreu a alteração
    @ManyToOne(optional = false)
    @JoinColumn(name = "dispositivo_id", nullable = false)
    private DispositivoIrrigacao dispositivo;

    // Status anterior e novo status
    @Column(name = "status_anterior", nullable = false)
    private Boolean statusAnterior;

    @Column(name = "status_novo", nullable = false)
    private Boolean statusNovo;

    // Comentário sobre a alteração
    @Column(name = "motivo", length = 500, nullable = false)
    private String motivo;

    // Data e hora da alteração
    @Column(name = "data_alteracao", nullable = false)
    private LocalDateTime dataAlteracao;

    // Usuário responsável pela alteração
    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
}
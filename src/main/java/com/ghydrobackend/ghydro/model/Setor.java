
package com.ghydrobackend.ghydro.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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
@Table(name = "setor")
public class Setor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome")
    private String nome;

    @Column(columnDefinition = "TEXT")
    private String poligonoGeografico;

    // ==========================================
    // PROPRIEDADE
    // ==========================================

    @ManyToOne
    @JoinColumn(name = "propriedade_id")
    private Propriedade propriedade;

    // ==========================================
    // TIPO DE SOLO
    // ==========================================

    @ManyToOne
    @JoinColumn(name = "tipo_solo_id")
    private TipoSolo tipoSolo;

    // ==========================================
    // DISPOSITIVOS DE IRRIGAÇÃO
    // ==========================================

    @OneToMany(
            mappedBy = "setor",
            cascade = CascadeType.REMOVE
    )
    @JsonIgnore
    private List<DispositivoIrrigacao> dispositivos =
            new ArrayList<>();

    // ==========================================
    // PLANTIOS
    // ==========================================

    @OneToMany(
            mappedBy = "setor",
            cascade = CascadeType.REMOVE
    )
    private List<Plantio> plantios =
            new ArrayList<>();

    // ==========================================
    // SENSORES
    // ==========================================

    @OneToMany(
            mappedBy = "setor",
            cascade = CascadeType.REMOVE
    )
    @JsonIgnore
    private List<Sensor> sensores =
            new ArrayList<>();
}

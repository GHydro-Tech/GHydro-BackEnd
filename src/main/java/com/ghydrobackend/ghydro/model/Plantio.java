
package com.ghydrobackend.ghydro.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ghydrobackend.ghydro.model.enums.StatusPlantio;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "plantio")
public class Plantio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Cultura utilizada no plantio
    @ManyToOne
    @JoinColumn(name = "cultura_id")
    private Cultura cultura;

    @Column(name = "dataPlantio")
    private LocalDate dataPlantio;

    @Column(name = "dataColheitaEstimada")
    private LocalDate dataColheitaEstimada;

    @Column(name = "dataColheitaReal")
    private LocalDate dataColheitaReal;

    @Enumerated(EnumType.STRING)
    @Column
    private StatusPlantio statusPlantio;

    // Excluir execuções de manejo junto com o plantio
    @OneToMany(
            mappedBy = "plantio",
            cascade = CascadeType.ALL
    )
    @JsonIgnore
    private List<ExecucaoManejo> manejos = new ArrayList<>();

    @OneToMany(
            mappedBy = "plantio",
            cascade = CascadeType.REMOVE
    )
    @JsonIgnore
    private List<Recomendacao> recomendacoes = new ArrayList<>();

    // Setor ao qual o plantio pertence
    @ManyToOne
    @JoinColumn(name = "setor_id")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Setor setor;
}

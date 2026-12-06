
package com.ghydrobackend.ghydro.model;

import java.time.LocalDateTime;
import java.util.List;

import com.ghydrobackend.ghydro.model.enums.StatusRecomendacao;
import com.ghydrobackend.ghydro.model.enums.TipoAcao;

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
@Table(name = "recomendacao")
public class Recomendacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Plantio relacionado à recomendação
    @ManyToOne
    @JoinColumn(name = "plantio_id")
    private Plantio plantio;

    @Column(name = "dataGeracao")
    private LocalDateTime dataGeracao;

    @Enumerated(EnumType.STRING)
    @Column
    private TipoAcao tipoAcao;

    @Column(name = "quantidade")
    private Integer quantidade;

    @Column(name = "duracao")
    private String duracao;

    @Column(name = "observacoes")
    private String observacoes;

    @Column(name = "agenteResponsavel")
    private String agenteResponsavel;

    @Enumerated(EnumType.STRING)
    @Column
    private StatusRecomendacao status;

    @Column(name = "dataConclusao")
    private LocalDateTime dataConclusao;

    // Excluir execuções vinculadas à recomendação
    @OneToMany(
            mappedBy = "recomendacao",
            cascade = CascadeType.REMOVE
    )
    private List<ExecucaoManejo> execucoes;
}

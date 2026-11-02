
package com.ghydrobackend.ghydro.repository;

import com.ghydrobackend.ghydro.model.DispositivoIrrigacao;
import com.ghydrobackend.ghydro.model.Proprietario;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DispositivoIrrigacaoRepository
        extends JpaRepository<DispositivoIrrigacao, Long> {

    // Valida nome duplicado dentro do setor
    boolean existsByNomeAndSetorId(String nome, Long setorId);

    boolean existsByNomeAndSetorIdAndIdNot(
            String nome,
            Long setorId,
            Long id
    );

    // Mantém a consulta existente por proprietário
    List<DispositivoIrrigacao> findAllBySetorPropriedadeProprietario(
            Proprietario proprietario
    );

    // Lista todos os dispositivos de um setor,
    // incluindo os desativados
    List<DispositivoIrrigacao> findAllBySetorId(Long setorId);

    // Verifica se o setor já possui dispositivo ativo
    boolean existsBySetorIdAndAtivoTrue(Long setorId);

    // Localiza automaticamente o dispositivo ativo
    Optional<DispositivoIrrigacao> findBySetorIdAndAtivoTrue(
            Long setorId
    );
}

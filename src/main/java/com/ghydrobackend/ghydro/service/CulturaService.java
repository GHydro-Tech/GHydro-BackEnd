package com.ghydrobackend.ghydro.service;

import com.ghydrobackend.ghydro.model.Cultura;
import com.ghydrobackend.ghydro.repository.CulturaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CulturaService {

    @Autowired
    private CulturaRepository culturaRepository;

    public List<Cultura> listarCultura() {
        return culturaRepository.findAll();
    }

    public Cultura buscarPorId(Long id) {
        return culturaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cultura não encontrada com o ID: " + id));
    }

    @Transactional
    public Cultura salvarCultura(Cultura cultura) {
        // 1. Valida dados obrigatórios básicos
        validarCamposObrigatorios(cultura);

        // 2. Valida duplicidade (Regra de Negócio)
        if (culturaRepository.existsByNomePopularAndVariedade(cultura.getNomePopular(), cultura.getVariedade())) {
            throw new IllegalArgumentException(
                    "Já existe uma cultura cadastrada com o nome '" + cultura.getNomePopular() +
                            "' e variedade '" + cultura.getVariedade() + "'."
            );
        }

        return culturaRepository.save(cultura);
    }

    @Transactional
    public Cultura atualizarCultura(Long id, Cultura culturaAtualizada) {
        // Garante que o ID existe antes de tentar atualizar
        Cultura culturaExistente = buscarPorId(id);

        validarCamposObrigatorios(culturaAtualizada);

        // Valida se a alteração vai gerar um conflito com OUTRO registro
        boolean jaExiste = culturaRepository.existsByNomePopularAndVariedadeAndIdNot(
                culturaAtualizada.getNomePopular(),
                culturaAtualizada.getVariedade(),
                id
        );

        if (jaExiste) {
            throw new IllegalArgumentException(
                    "Já existe outra cultura com este nome e variedade."
            );
        }

        // Atualiza os dados da cultura
        culturaExistente.setNomeCientifico(culturaAtualizada.getNomeCientifico());
        culturaExistente.setNomePopular(culturaAtualizada.getNomePopular());
        culturaExistente.setVariedade(culturaAtualizada.getVariedade());

        // NOVOS CAMPOS - Umidade da cultura
        culturaExistente.setUmidadeMinima(culturaAtualizada.getUmidadeMinima());
        culturaExistente.setUmidadeMaxima(culturaAtualizada.getUmidadeMaxima());

        // Se precisar atualizar a lista de estados fenológicos, a lógica seria aqui

        return culturaRepository.save(culturaExistente);
    }

    public void deletarCultura(Long id) {
        if (!culturaRepository.existsById(id)) {
            throw new EntityNotFoundException("Cultura não encontrada para exclusão.");
        }
        culturaRepository.deleteById(id);
    }


    private void validarCamposObrigatorios(Cultura cultura) {

        // Validação do nome popular
        if (cultura.getNomePopular() == null ||
                cultura.getNomePopular().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "O nome popular é obrigatório."
            );
        }

        // Validação da variedade
        if (cultura.getVariedade() == null ||
                cultura.getVariedade().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "A variedade é obrigatória."
            );
        }

        // Validação dos limites de umidade
        if (cultura.getUmidadeMinima() == null ||
                cultura.getUmidadeMaxima() == null) {
            throw new IllegalArgumentException(
                    "A umidade mínima e máxima são obrigatórias."
            );
        }

        double minima = cultura.getUmidadeMinima();
        double maxima = cultura.getUmidadeMaxima();

        // Os valores devem estar entre 0 e 100
        if (!Double.isFinite(minima) ||
                !Double.isFinite(maxima) ||
                minima < 0 ||
                maxima > 100 ||
                minima >= maxima) {
            throw new IllegalArgumentException(
                    "A umidade mínima e máxima devem estar entre 0 e 100, " +
                            "e a mínima deve ser menor que a máxima."
            );
        }
    }
}
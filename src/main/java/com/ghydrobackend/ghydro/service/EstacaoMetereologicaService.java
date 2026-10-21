package com.ghydrobackend.ghydro.service;

import com.ghydrobackend.ghydro.model.EstacaoMetereologica;
import com.ghydrobackend.ghydro.repository.EstacaoMetereologicaRepository;
import com.ghydrobackend.ghydro.repository.PropriedadeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EstacaoMetereologicaService {

    @Autowired
    private EstacaoMetereologicaRepository estacaoMetereologicaRepository;

    @Autowired
    private PropriedadeRepository propriedadeRepository;

    public EstacaoMetereologica buscarPorId(Long id) {
        return estacaoMetereologicaRepository.findById(id).orElseThrow(() -> new RuntimeException("EstacaoMetereologica não encontrado com o ID: " + id));
    }

    public EstacaoMetereologica salvarEstacaoMetereologica(EstacaoMetereologica estacaoMetereologica) {
        // 1. Grava a estação primeiro
        EstacaoMetereologica estacaoSalva = estacaoMetereologicaRepository.save(estacaoMetereologica);

        // 2. Lê a propriedade diretamente da lista que o Angular enviou
        if (estacaoMetereologica.getPropriedades() != null && !estacaoMetereologica.getPropriedades().isEmpty()) {
            Long idFazenda = estacaoMetereologica.getPropriedades().get(0).getId();

            System.out.println("==== SUCESSO! ID DA FAZENDA ENCONTRADO: " + idFazenda + " ====");

            // Faz o vínculo na tabela propriedade_estacao
            propriedadeRepository.findById(idFazenda).ifPresent(fazenda -> {
                fazenda.getEstacoes().add(estacaoSalva);
                propriedadeRepository.save(fazenda);
            });
        }

        return estacaoSalva;
    }

    public List<EstacaoMetereologica> listarEstacaoMetereologica() {
        return estacaoMetereologicaRepository.findAll();
    }

    public EstacaoMetereologica atualizarEstacaoMetereologica(EstacaoMetereologica estacaoMetereologica) {
        return estacaoMetereologicaRepository.save(estacaoMetereologica);
    }

    public void deletarEstacaoMetereologica(Long id) {
        estacaoMetereologicaRepository.deleteById(id);
    }

    public EstacaoMetereologica buscarPorPropriedade(Long propriedadeId) {
        // Agora recebe a lista do repositório
        List<EstacaoMetereologica> estacoes = estacaoMetereologicaRepository.findByPropriedadesId(propriedadeId);

        // Se a lista não estiver vazia, devolve a primeira estação
        if (estacoes != null && !estacoes.isEmpty()) {
            return estacoes.get(0);
        }

        // Se estiver vazia, devolve null (o Angular vai mostrar "Nenhuma estação vinculada")
        return null;
    }
}

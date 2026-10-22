package com.ghydrobackend.ghydro.service;

import com.ghydrobackend.ghydro.model.LeituraSensor;
import com.ghydrobackend.ghydro.model.Sensor;
import com.ghydrobackend.ghydro.repository.LeituraSensorRepository;
import com.ghydrobackend.ghydro.repository.SensorRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ghydrobackend.ghydro.model.enums.StatusSensor;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LeituraSensorService {

    @Autowired
    private LeituraSensorRepository leituraSensorRepository;

    @Autowired
    private SensorRepository sensorRepository;

    public List<LeituraSensor> listarLeituraSensor() {
        return leituraSensorRepository.findAll();
    }

    public LeituraSensor buscarPorId(Long id) {
        return leituraSensorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Leitura de sensor não encontrada com o ID: " + id));
    }


    @Transactional
    public LeituraSensor salvarLeituraSensor(LeituraSensor leitura) {

        // 1. Valida os dados recebidos
        validarCamposObrigatorios(leitura);

        // 2. Busca o sensor completo no banco
        carregarSensor(leitura);

        // 3. Evita leituras duplicadas no mesmo horário
        if (leituraSensorRepository.existsBySensorIdAndTimestamp(
                leitura.getSensor().getId(),
                leitura.getTimestamp())) {

            throw new IllegalArgumentException(
                    "Já existe uma leitura registrada para este sensor neste exato momento."
            );
        }

        // 4. Salva a leitura no banco
        LeituraSensor leituraSalva =
                leituraSensorRepository.save(leitura);

        // 5. Recupera o sensor vinculado
        Sensor sensor = leitura.getSensor();

        // 6. Verifica se a leitura é recente
        LocalDateTime limite = LocalDateTime.now().minusHours(6);

        // 7. Se estava sem resposta e voltou a enviar dados,
        // altera automaticamente para ATIVO
        if (sensor.getStatus() == StatusSensor.SEM_RESPOSTA
                && leitura.getTimestamp().isAfter(limite)) {

            sensor.setStatus(StatusSensor.ATIVO);

            sensorRepository.save(sensor);

            System.out.println(
                    "Sensor #" + sensor.getId()
                            + " voltou a transmitir. Status alterado para ATIVO."
            );
        }

        return leituraSalva;
    }


    public List<LeituraSensor> listarPorSensor(Long sensorId) {
        return leituraSensorRepository.findBySensorIdOrderByTimestampAsc(sensorId);
    }

    @Transactional
    public LeituraSensor atualizarLeituraSensor(Long id, LeituraSensor leituraAtualizada) {
        LeituraSensor existente = buscarPorId(id);

        validarCamposObrigatorios(leituraAtualizada);

        // Se mudou o sensor (raríssimo em telemetria, mas possível em correção manual)
        if (leituraAtualizada.getSensor() != null) {
            carregarSensor(leituraAtualizada);
            existente.setSensor(leituraAtualizada.getSensor());
        }

        // Atualiza dados
        existente.setTimestamp(leituraAtualizada.getTimestamp());
        existente.setValorBruto(leituraAtualizada.getValorBruto());
        existente.setValorTratado(leituraAtualizada.getValorTratado());
        existente.setUnidadeMedida(leituraAtualizada.getUnidadeMedida());

        return leituraSensorRepository.save(existente);
    }

    public void deletarLeituraSensor(Long id) {
        if (!leituraSensorRepository.existsById(id)) {
            throw new EntityNotFoundException("Leitura não encontrada para exclusão.");
        }
        leituraSensorRepository.deleteById(id);
    }

    // --- Métodos Auxiliares ---

    private void validarCamposObrigatorios(LeituraSensor l) {
        if (l.getTimestamp() == null) {
            throw new IllegalArgumentException("O timestamp (data/hora) da leitura é obrigatório.");
        }
        if (l.getTimestamp().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("A data da leitura não pode ser no futuro.");
        }
        if (l.getUnidadeMedida() == null) {
            throw new IllegalArgumentException("A unidade de medida é obrigatória.");
        }
    }

    private void carregarSensor(LeituraSensor l) {
        if (l.getSensor() == null || l.getSensor().getId() == null) {
            throw new IllegalArgumentException("É obrigatório informar o Sensor.");
        }

        Sensor sensor = sensorRepository.findById(l.getSensor().getId())
                .orElseThrow(() -> new EntityNotFoundException("O Sensor informado não existe."));

        l.setSensor(sensor);
    }
}
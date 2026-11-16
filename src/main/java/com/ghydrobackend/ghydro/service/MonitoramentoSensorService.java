
package com.ghydrobackend.ghydro.service;

import com.ghydrobackend.ghydro.model.Sensor;
import com.ghydrobackend.ghydro.model.enums.StatusSensor;
import com.ghydrobackend.ghydro.repository.SensorRepository;
import com.ghydrobackend.ghydro.repository.LeituraSensorRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MonitoramentoSensorService {

    @Autowired
    private SensorRepository sensorRepository;

    @Autowired
    private LeituraSensorRepository leituraSensorRepository;

    // Executa a cada 5 minutos
    @Scheduled(fixedDelay = 300000)
    @Transactional
    public void verificarSensoresSemResposta() {

        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime limite = agora.minusHours(6);

        List<Sensor> sensores = sensorRepository.findAll();

        for (Sensor sensor : sensores) {

            StatusSensor statusAtual = sensor.getStatus();

            // Não alterar sensores em manutenção ou inativos
            if (statusAtual != StatusSensor.ATIVO &&
                    statusAtual != StatusSensor.SEM_RESPOSTA) {
                continue;
            }

            // Busca a última leitura registrada
            LocalDateTime ultimaLeitura =
                    leituraSensorRepository.buscarUltimaLeitura(
                            sensor.getId()
                    );

            // Caso nunca tenha enviado leituras,
            // considera a data de instalação
            if (ultimaLeitura == null) {
                ultimaLeitura = sensor.getDataInstalacao();
            }

            if (ultimaLeitura == null) {
                continue;
            }

            // Verifica se a última leitura está
            // dentro do intervalo de 6 horas
            boolean leituraRecente =
                    ultimaLeitura.isAfter(limite);

            // SENSOR VOLTOU A TRANSMITIR
            if (leituraRecente &&
                    statusAtual == StatusSensor.SEM_RESPOSTA) {

                sensor.setStatus(StatusSensor.ATIVO);
                sensorRepository.save(sensor);

                System.out.println(
                        "Sensor #" + sensor.getId() +
                                " voltou a transmitir. Status: ATIVO."
                );
            }

            // SENSOR PAROU DE TRANSMITIR
            else if (!leituraRecente &&
                    statusAtual == StatusSensor.ATIVO) {

                sensor.setStatus(StatusSensor.SEM_RESPOSTA);
                sensorRepository.save(sensor);

                System.out.println(
                        "Sensor #" + sensor.getId() +
                                " está há 6 horas sem transmitir. " +
                                "Status: SEM_RESPOSTA."
                );
            }
        }
    }
}

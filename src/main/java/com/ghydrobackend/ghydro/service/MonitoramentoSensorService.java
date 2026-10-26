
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

    @Scheduled(fixedDelay = 300000)
    @Transactional
    public void verificarSensoresSemResposta() {

        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime limite = agora.minusHours(6);

        List<Sensor> sensores = sensorRepository.findAll();

        for (Sensor sensor : sensores) {

            // Somente sensores ativos são monitorados
            if (sensor.getStatus() != StatusSensor.ATIVO) {
                continue;
            }

            LocalDateTime ultimaLeitura =
                    leituraSensorRepository.buscarUltimaLeitura(
                            sensor.getId()
                    );

            // Sensor sem leituras: utiliza data de instalação
            if (ultimaLeitura == null) {
                ultimaLeitura = sensor.getDataInstalacao();
            }

            if (ultimaLeitura == null) {
                continue;
            }

            // Se passou 6 horas sem enviar dados
            if (!ultimaLeitura.isAfter(limite)) {

                sensor.setStatus(StatusSensor.SEM_RESPOSTA);

                sensorRepository.save(sensor);

                System.out.println(
                        "Sensor #" + sensor.getId()
                                + " alterado para SEM_RESPOSTA."
                );
            }
        }
    }
}

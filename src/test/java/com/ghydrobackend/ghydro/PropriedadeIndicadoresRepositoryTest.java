package com.ghydrobackend.ghydro;

import com.ghydrobackend.ghydro.model.LeituraSensor;
import com.ghydrobackend.ghydro.model.Propriedade;
import com.ghydrobackend.ghydro.model.Proprietario;
import com.ghydrobackend.ghydro.model.Sensor;
import com.ghydrobackend.ghydro.model.Setor;
import com.ghydrobackend.ghydro.model.enums.TipoSensor;
import com.ghydrobackend.ghydro.model.enums.UnidadeMedida;
import com.ghydrobackend.ghydro.repository.LeituraSensorRepository;
import com.ghydrobackend.ghydro.repository.SensorRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:indicadores;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class PropriedadeIndicadoresRepositoryTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private SensorRepository sensorRepository;

    @Autowired
    private LeituraSensorRepository leituraSensorRepository;

    @Test
    void limitaConsultasAFazendaETrazLeiturasOrdenadas() {
        Propriedade fazenda = propriedade("Fazenda A");
        Propriedade outraFazenda = propriedade("Fazenda B");
        Sensor umidade = sensor(fazenda, List.of(TipoSensor.UMIDADE, TipoSensor.TEMPERATURA));
        Sensor temperatura = sensor(fazenda, List.of(TipoSensor.TEMPERATURA));
        Sensor umidadeAlheia = sensor(outraFazenda, List.of(TipoSensor.UMIDADE));

        LocalDateTime agora = LocalDateTime.of(2026, 10, 13, 12, 0);
        LeituraSensor antiga = leitura(umidade, agora.minusHours(2), UnidadeMedida.PORCENTAGEM);
        LeituraSensor empateIdMenor = leitura(umidade, agora.minusHours(1), UnidadeMedida.PORCENTAGEM);
        LeituraSensor empateIdMaior = leitura(umidade, agora.minusHours(1), UnidadeMedida.PORCENTAGEM);
        leitura(umidade, agora.minusMinutes(1), UnidadeMedida.PORCENTAGEM, Double.NaN);
        leitura(umidade, agora.minusMinutes(2), UnidadeMedida.PORCENTAGEM, 110);
        leitura(umidade, agora.minusMinutes(3), UnidadeMedida.PORCENTAGEM, -1);
        leitura(umidade, agora.plusMinutes(1), UnidadeMedida.PORCENTAGEM);
        leitura(umidade, agora.minusMinutes(1), UnidadeMedida.KPA);
        leitura(temperatura, agora.minusMinutes(1), UnidadeMedida.PORCENTAGEM);
        leitura(umidadeAlheia, agora.minusMinutes(1), UnidadeMedida.PORCENTAGEM);
        entityManager.flush();
        entityManager.clear();

        assertEquals(List.of(umidade.getId(), temperatura.getId()),
                sensorRepository.findAllBySetorPropriedadeId(fazenda.getId()).stream().map(Sensor::getId).toList());
        assertEquals(List.of(empateIdMaior.getId(), empateIdMenor.getId(), antiga.getId()),
                leituraSensorRepository.findLeiturasPorPropriedadeTipoEUnidade(
                        fazenda.getId(), TipoSensor.UMIDADE, UnidadeMedida.PORCENTAGEM,
                        agora, PageRequest.of(0, 10))
                        .stream().map(LeituraSensor::getId).toList());
        assertEquals(List.of(empateIdMaior.getId()),
                leituraSensorRepository.findLeiturasPorPropriedadeTipoEUnidade(
                        fazenda.getId(), TipoSensor.UMIDADE, UnidadeMedida.PORCENTAGEM,
                        agora, PageRequest.of(0, 1))
                        .stream().map(LeituraSensor::getId).toList());
    }

    private Propriedade propriedade(String nome) {
        Proprietario dono = new Proprietario();
        dono.setNome(nome);
        entityManager.persist(dono);

        Propriedade propriedade = new Propriedade();
        propriedade.setNome(nome);
        propriedade.setLocalizacao("Localização de teste");
        propriedade.setProprietario(dono);
        entityManager.persist(propriedade);
        return propriedade;
    }

    private Sensor sensor(Propriedade propriedade, List<TipoSensor> tipos) {
        Setor setor = new Setor();
        setor.setNome("Setor de teste");
        setor.setPropriedade(propriedade);
        entityManager.persist(setor);

        Sensor sensor = new Sensor();
        sensor.setSetor(setor);
        sensor.setTipos(tipos);
        entityManager.persist(sensor);
        return sensor;
    }

    private LeituraSensor leitura(Sensor sensor, LocalDateTime horario, UnidadeMedida unidade) {
        return leitura(sensor, horario, unidade, 50);
    }

    private LeituraSensor leitura(Sensor sensor, LocalDateTime horario, UnidadeMedida unidade, double valor) {
        LeituraSensor leitura = new LeituraSensor();
        leitura.setSensor(sensor);
        leitura.setTimestamp(horario);
        leitura.setUnidadeMedida(unidade);
        leitura.setValorTratado(valor);
        entityManager.persist(leitura);
        return leitura;
    }
}

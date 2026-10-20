package com.ghydrobackend.ghydro;

import com.ghydrobackend.ghydro.dto.IndicadoresPropriedadeDTO;
import com.ghydrobackend.ghydro.model.LeituraSensor;
import com.ghydrobackend.ghydro.model.Propriedade;
import com.ghydrobackend.ghydro.model.Proprietario;
import com.ghydrobackend.ghydro.model.Sensor;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.model.enums.TipoSensor;
import com.ghydrobackend.ghydro.model.enums.UnidadeMedida;
import com.ghydrobackend.ghydro.model.enums.UserRole;
import com.ghydrobackend.ghydro.repository.LeituraSensorRepository;
import com.ghydrobackend.ghydro.repository.PropriedadeRepository;
import com.ghydrobackend.ghydro.repository.ProprietarioRepository;
import com.ghydrobackend.ghydro.repository.SensorRepository;
import com.ghydrobackend.ghydro.security.FarmAccessService;
import com.ghydrobackend.ghydro.service.PropriedadeService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PropriedadeIndicadoresServiceTest {

    @InjectMocks
    private PropriedadeService service;

    @Mock
    private PropriedadeRepository propriedadeRepository;

    @Mock
    private ProprietarioRepository proprietarioRepository;

    @Mock
    private SensorRepository sensorRepository;

    @Mock
    private LeituraSensorRepository leituraSensorRepository;

    @Mock
    private FarmAccessService farmAccessService;

    private final Long propriedadeId = 17L;

    @BeforeEach
    void autenticarProdutorDaPropriedade() {
        Proprietario dono = new Proprietario();
        dono.setId(3L);
        Propriedade propriedade = new Propriedade();
        propriedade.setId(propriedadeId);
        propriedade.setProprietario(dono);
        when(propriedadeRepository.findById(propriedadeId)).thenReturn(Optional.of(propriedade));

        Usuario usuario = new Usuario();
        usuario.setRole(UserRole.PRODUTOR);
        usuario.setProprietario(dono);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities()));
    }

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void calculaMediaValidaEUsaLeituraMaisRecenteDaConsultaLimitada() {
        when(sensorRepository.findAllBySetorPropriedadeId(propriedadeId)).thenReturn(List.of(
                sensor(20.0), sensor(80.0), sensor(null), sensor(-1.0),
                sensor(101.0), sensor(Double.NaN), sensor(Double.POSITIVE_INFINITY)));

        LocalDateTime esperada = LocalDateTime.now().minusHours(1);
        when(leituraSensorRepository.findLeiturasPorPropriedadeTipoEUnidade(
                eq(propriedadeId), eq(TipoSensor.UMIDADE), eq(UnidadeMedida.PORCENTAGEM),
                any(LocalDateTime.class), eq(PageRequest.of(0, 1))))
                .thenReturn(List.of(leitura(42.5, esperada)));

        IndicadoresPropriedadeDTO indicadores = service.buscarIndicadores(propriedadeId);

        assertEquals(50.0, indicadores.bateriaMedia());
        assertEquals(42.5, indicadores.umidade());
        assertEquals(esperada, indicadores.umidadeTimestamp());
        verify(leituraSensorRepository).findLeiturasPorPropriedadeTipoEUnidade(
                eq(propriedadeId), eq(TipoSensor.UMIDADE), eq(UnidadeMedida.PORCENTAGEM),
                any(LocalDateTime.class), eq(PageRequest.of(0, 1)));
    }

    @Test
    void retornaNulosSemSensorOuLeituraValidos() {
        when(sensorRepository.findAllBySetorPropriedadeId(propriedadeId)).thenReturn(List.of(sensor(null)));
        when(leituraSensorRepository.findLeiturasPorPropriedadeTipoEUnidade(
                eq(propriedadeId), eq(TipoSensor.UMIDADE), eq(UnidadeMedida.PORCENTAGEM),
                any(LocalDateTime.class), eq(PageRequest.of(0, 1))))
                .thenReturn(List.of());

        IndicadoresPropriedadeDTO indicadores = service.buscarIndicadores(propriedadeId);

        assertNull(indicadores.bateriaMedia());
        assertNull(indicadores.umidade());
        assertNull(indicadores.umidadeTimestamp());
    }

    @Test
    void bloqueiaPropriedadeDeOutroProdutorAntesDeConsultarIndicadores() {
        doThrow(new AccessDeniedException("Sem acesso à propriedade"))
                .when(farmAccessService).assertCanAccess(any(Propriedade.class));

        assertThrows(AccessDeniedException.class, () -> service.buscarIndicadores(propriedadeId));
        verify(sensorRepository, never()).findAllBySetorPropriedadeId(any());
        verify(leituraSensorRepository, never()).findLeiturasPorPropriedadeTipoEUnidade(
                any(), any(), any(), any(), any());
    }

    @Test
    void propriedadeInexistenteNaoConsultaIndicadores() {
        when(propriedadeRepository.findById(propriedadeId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.buscarIndicadores(propriedadeId));
        verify(sensorRepository, never()).findAllBySetorPropriedadeId(any());
    }

    private Sensor sensor(Double bateria) {
        Sensor sensor = new Sensor();
        sensor.setNivelBateria(bateria);
        return sensor;
    }

    private LeituraSensor leitura(double valor, LocalDateTime horario) {
        LeituraSensor leitura = new LeituraSensor();
        leitura.setValorTratado(valor);
        leitura.setTimestamp(horario);
        return leitura;
    }
}


package com.ghydrobackend.ghydro.service;

import com.ghydrobackend.ghydro.model.Sensor;
import com.ghydrobackend.ghydro.model.Setor;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.model.enums.StatusSensor;
import com.ghydrobackend.ghydro.model.enums.TipoSensor;
import com.ghydrobackend.ghydro.model.enums.UserRole;
import com.ghydrobackend.ghydro.repository.SensorRepository;
import com.ghydrobackend.ghydro.repository.UsuarioRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
public class SensorService {

    @Autowired
    private SensorRepository sensorRepository;

    @Autowired
    private SetorService setorService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // ==========================================
    // OBTER USUÁRIO LOGADO
    // ==========================================

    private Usuario obterUsuarioLogado() {

        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {
            throw new AccessDeniedException(
                    "Usuário não autenticado."
            );
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof Usuario) {
            return (Usuario) principal;
        }

        if (principal instanceof String) {
            Usuario usuario = (Usuario) usuarioRepository
                    .findByEmail((String) principal);

            if (usuario != null) {
                return usuario;
            }
        }

        throw new AccessDeniedException(
                "Não foi possível identificar o usuário logado."
        );
    }

    // ==========================================
    // LISTAR SENSORES
    // ==========================================

    public List<Sensor> listarSensor() {

        Usuario usuarioLogado = obterUsuarioLogado();

        if (usuarioLogado.getRole() == UserRole.PRODUTOR) {

            if (usuarioLogado.getProprietario() == null) {
                return Collections.emptyList();
            }

            return sensorRepository
                    .findAllBySetorPropriedadeProprietarioAndSetorPropriedadeAtivoTrue(
                            usuarioLogado.getProprietario()
                    );
        }

        return sensorRepository
                .findAllBySetorPropriedadeAtivoTrue();
    }

    // ==========================================
    // BUSCAR SENSOR POR ID
    // ==========================================

    public Sensor buscarPorId(Long id) {

        Sensor sensor = sensorRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Sensor não encontrado com ID: " + id
                        )
                );

        if (sensor.getSetor() == null) {
            throw new EntityNotFoundException(
                    "Sensor não possui setor vinculado."
            );
        }

        // Verifica propriedade ativa e acesso do usuário
        setorService.buscarPorId(sensor.getSetor().getId());

        return sensor;
    }

    // ==========================================
    // CADASTRAR SENSOR
    // ==========================================

    @Transactional
    public Sensor salvarSensor(Sensor sensor) {

        validarCamposObrigatorios(sensor);
        validarRegrasTecnicas(sensor);

        carregarSetor(sensor);

        return sensorRepository.save(sensor);
    }

    // ==========================================
    // ATUALIZAR SENSOR
    // ==========================================

    @Transactional
    public Sensor atualizarSensor(
            Long id,
            Sensor sensorAtualizado) {

        Sensor sensorExistente = buscarPorId(id);

        validarCamposObrigatorios(sensorAtualizado);
        validarRegrasTecnicas(sensorAtualizado);

        if (sensorAtualizado.getSetor() != null) {
            carregarSetor(sensorAtualizado);

            sensorExistente.setSetor(
                    sensorAtualizado.getSetor()
            );
        }

        sensorExistente.setTipos(sensorAtualizado.getTipos());
        sensorExistente.setStatus(sensorAtualizado.getStatus());

        sensorExistente.setDataInstalacao(
                sensorAtualizado.getDataInstalacao()
        );

        // Só atualiza a bateria se um valor for informado.
        if (sensorAtualizado.getNivelBateria() != null) {
            sensorExistente.setNivelBateria(
                    sensorAtualizado.getNivelBateria()
            );
        }

        return sensorRepository.save(sensorExistente);
    }

    // ==========================================
    // EXCLUIR SENSOR
    // ==========================================

    @Transactional
    public void deletarSensor(Long id) {

        Sensor sensor = buscarPorId(id);

        sensorRepository.delete(sensor);
    }

    // ==========================================
    // LISTAR SENSORES POR SETOR
    // ==========================================

    public List<Sensor> listarSensoresPorSetor(Long setorId) {

        // Verifica se a propriedade está ativa
        // e se o usuário pode acessar o setor
        setorService.buscarPorId(setorId);

        Usuario usuarioLogado = obterUsuarioLogado();

        if (usuarioLogado.getRole() == UserRole.PRODUTOR) {

            if (usuarioLogado.getProprietario() == null) {
                return Collections.emptyList();
            }

            return sensorRepository
                    .findAllBySetorIdAndSetorPropriedadeProprietarioAndSetorPropriedadeAtivoTrue(
                            setorId,
                            usuarioLogado.getProprietario()
                    );
        }

        return sensorRepository
                .findAllBySetorIdAndSetorPropriedadeAtivoTrue(
                        setorId
                );
    }

    // ==========================================
    // MÉTODOS AUXILIARES
    // ==========================================

    private void carregarSetor(Sensor sensor) {

        if (sensor.getSetor() == null ||
                sensor.getSetor().getId() == null) {

            throw new IllegalArgumentException(
                    "É obrigatório vincular o sensor a um setor."
            );
        }

        Setor setor = setorService.buscarPorId(
                sensor.getSetor().getId()
        );

        sensor.setSetor(setor);
    }

    private void validarCamposObrigatorios(Sensor sensor) {

        if (sensor.getStatus() == null) {
            throw new IllegalArgumentException(
                    "O status do sensor é obrigatório."
            );
        }

        if (sensor.getDataInstalacao() == null) {
            throw new IllegalArgumentException(
                    "A data de instalação é obrigatória."
            );
        }

        if (sensor.getTipos() == null ||
                sensor.getTipos().isEmpty()) {

            throw new IllegalArgumentException(
                    "O sensor deve possuir pelo menos um tipo."
            );
        }
    }

    private void validarRegrasTecnicas(Sensor sensor) {

        if (sensor.getNivelBateria() != null) {

            if (sensor.getNivelBateria() < 0 ||
                    sensor.getNivelBateria() > 100) {

                throw new IllegalArgumentException(
                        "O nível de bateria deve estar entre 0 e 100."
                );
            }
        }

        if (sensor.getDataInstalacao()
                .isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "A data de instalação não pode ser futura."
            );
        }
    }


    public List<TipoSensor> listarTiposSensor() {
        return Arrays.asList(TipoSensor.values());
    }

    public List<StatusSensor> listarStatusSensor() {
        return Arrays.asList(StatusSensor.values());
    }

    @Transactional
    public Sensor alterarStatus(Long id, StatusSensor novoStatus) {
        Sensor sensor = buscarPorId(id);

        sensor.setStatus(novoStatus);

        return sensorRepository.save(sensor);
    }

    public Sensor buscarSensorPorId(Long id) {
        return sensorRepository.findById(id).orElse(null);
    }

}

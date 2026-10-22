
package com.ghydrobackend.ghydro.controller;

import com.ghydrobackend.ghydro.model.Sensor;
import com.ghydrobackend.ghydro.model.enums.StatusSensor;
import com.ghydrobackend.ghydro.model.enums.TipoSensor;
import com.ghydrobackend.ghydro.service.SensorService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sensor")
@CrossOrigin("*")
public class SensorController {

    @Autowired
    private SensorService sensorService;

    // CADASTRAR SENSOR
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO')")
    public Sensor salvarSensor(@RequestBody Sensor sensor) {
        return sensorService.salvarSensor(sensor);
    }


    @GetMapping("/tipos")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO')")
    public List<TipoSensor> listarTiposSensor() {
        return sensorService.listarTiposSensor();
    }


    @GetMapping("/status")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO')")
    public List<StatusSensor> listarStatusSensor() {
        return sensorService.listarStatusSensor();
    }



    // LISTAR SENSORES DE PROPRIEDADES ATIVAS
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<Sensor> listarSensor() {
        return sensorService.listarSensor();
    }

    // LISTAR SENSORES POR SETOR
    @GetMapping("/setor/{setorId}")
    @PreAuthorize("isAuthenticated()")
    public List<Sensor> listarSensoresPorSetor(
            @PathVariable Long setorId) {

        return sensorService.listarSensoresPorSetor(setorId);
    }

    // ATUALIZAR SENSOR
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO')")
    public Sensor atualizarSensor(
            @PathVariable Long id,
            @RequestBody Sensor sensor) {

        return sensorService.atualizarSensor(id, sensor);
    }


    // BUSCAR SENSOR PELO ID
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Sensor> buscarSensorPorId(
            @PathVariable Long id) {

        Sensor sensor = sensorService.buscarSensorPorId(id);

        if (sensor == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(sensor);
    }


    // EXCLUIR SENSOR
    @DeleteMapping({"/{id}", "/{id}/"})
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO')")
    public ResponseEntity<Void> deletarSensor(
            @PathVariable Long id) {

        sensorService.deletarSensor(id);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO')")
    public Sensor alterarStatus(
            @PathVariable Long id,
            @RequestBody StatusSensor novoStatus) {

        return sensorService.alterarStatus(id, novoStatus);
    }
}

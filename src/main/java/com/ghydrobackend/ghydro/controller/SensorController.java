
package com.ghydrobackend.ghydro.controller;

import com.ghydrobackend.ghydro.model.Sensor;
import com.ghydrobackend.ghydro.service.SensorService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    // EXCLUIR SENSOR
    @DeleteMapping({"/{id}", "/{id}/"})
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO')")
    public ResponseEntity<Void> deletarSensor(
            @PathVariable Long id) {

        sensorService.deletarSensor(id);

        return ResponseEntity.noContent().build();
    }
}

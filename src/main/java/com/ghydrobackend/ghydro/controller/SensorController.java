package com.ghydrobackend.ghydro.controller;

import com.ghydrobackend.ghydro.model.Sensor;
import com.ghydrobackend.ghydro.service.SensorService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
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
@RequestMapping("sensor")
@CrossOrigin("*")
public class SensorController {

    @Autowired
    private SensorService sensorService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO')")
    public Sensor salvarSensor(@RequestBody Sensor sensor){
        return sensorService.salvarSensor(sensor);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO', 'ROLE_PRODUTOR')")
    public List<Sensor> listarSensor(){
        return sensorService.listarSensor();
    }

    @GetMapping("/setor/{setorId}")
    public List<Sensor> listarSensoresPorSetor(
            @PathVariable Long setorId) {

        return sensorService.listarSensoresPorSetor(setorId);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO')")
    public Sensor atualizarSensor(@PathVariable Long id, @RequestBody Sensor sensor) {
        // Agora passamos o ID da URL e o Objeto do Body para a Service
        return sensorService.atualizarSensor(id, sensor);
    }

    @DeleteMapping("/{id}/")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TECNICO')")
    public void deletarSensor(@PathVariable Long id){
        sensorService.deletarSensor(id);
    }
    
}

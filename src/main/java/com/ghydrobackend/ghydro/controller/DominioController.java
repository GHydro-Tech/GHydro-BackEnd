package com.ghydrobackend.ghydro.controller;

import com.ghydrobackend.ghydro.model.enums.Moeda; // Verifique se o caminho do seu Enum está correto
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("dominios")
@CrossOrigin("*")
public class DominioController {

    @GetMapping("/moedas")
    @PreAuthorize("isAuthenticated()") // Só quem está logado pode ver
    public List<String> listarMoedas() {
        // Transforma o seu Enum do Java numa lista de Strings ["BRL", "USD", "EUR"]
        return Arrays.stream(Moeda.values())
                .map(Moeda::name)
                .collect(Collectors.toList());
    }
}
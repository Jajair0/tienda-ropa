package com.melodys.tiendaropa.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InicioController {
    @GetMapping("/")
    public Map<String, String> estado() {
        return Map.of("mensaje", "API de Tienda de Ropa funcionando correctamente");
    }
}

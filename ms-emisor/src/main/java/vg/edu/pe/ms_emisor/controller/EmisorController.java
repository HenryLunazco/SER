package vg.edu.pe.ms_emisor.controller;

import vg.edu.pe.ms_emisor.service.JweService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class EmisorController {

    private final JweService jweService;

    public EmisorController(JweService jweService) {
        this.jweService = jweService;
    }

    @PostMapping("/enviar")
    public Mono<Map<String, Object>> enviar(@RequestBody Map<String, Object> body) {
        return jweService.cifrarYEnviar(body);
    }
}

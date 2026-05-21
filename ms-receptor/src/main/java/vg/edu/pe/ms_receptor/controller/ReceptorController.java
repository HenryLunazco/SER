package vg.edu.pe.ms_receptor.controller;

import vg.edu.pe.ms_receptor.service.JweService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ReceptorController {

    private final JweService jweService;

    public ReceptorController(JweService jweService) {
        this.jweService = jweService;
    }

    @PostMapping("/recibir")
    public Mono<Map<String, Object>> recibir(@RequestBody Map<String, String> body) {
        return jweService.descifrar(body.get("jwe"));
    }
}

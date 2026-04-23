package vg.cfb.Demo_AES_CFB.handler;

import vg.cfb.Demo_AES_CFB.crypto.AesCfbService;
import vg.cfb.Demo_AES_CFB.model.CipherRecord;
import vg.cfb.Demo_AES_CFB.repository.CipherRecordRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Map;

@Component
public class CipherHandler {

    private final AesCfbService aesCfbService;
    private final CipherRecordRepository repository;

    public CipherHandler(AesCfbService aesCfbService,
            CipherRecordRepository repository) {
        this.aesCfbService = aesCfbService;
        this.repository = repository;
    }

    // POST /api/encrypt body: { "text": "Hola mundo" }
    public Mono<ServerResponse> encrypt(ServerRequest request) {
        return request.bodyToMono(Map.class)
                .flatMap(body -> {
                    String plainText = (String) body.get("text");
                    try {
                        String encrypted = aesCfbService.encrypt(plainText);
                        CipherRecord record = new CipherRecord(
                                plainText, encrypted, "ENCRYPT", LocalDateTime.now());
                        return repository.save(record)
                                .flatMap(saved -> ServerResponse.ok().bodyValue(Map.of(
                                        "id", saved.getId(),
                                        "plainText", plainText,
                                        "cipherText", encrypted,
                                        "operation", "ENCRYPT")));
                    } catch (Exception e) {
                        return ServerResponse.badRequest()
                                .bodyValue(Map.of("error", e.getMessage()));
                    }
                });
    }

    // POST /api/decrypt body: { "text": "<base64 cifrado>" }
    public Mono<ServerResponse> decrypt(ServerRequest request) {
        return request.bodyToMono(Map.class)
                .flatMap(body -> {
                    String cipherText = (String) body.get("text");
                    try {
                        String decrypted = aesCfbService.decrypt(cipherText);
                        CipherRecord record = new CipherRecord(
                                decrypted, cipherText, "DECRYPT", LocalDateTime.now());
                        return repository.save(record)
                                .flatMap(saved -> ServerResponse.ok().bodyValue(Map.of(
                                        "id", saved.getId(),
                                        "plainText", decrypted,
                                        "cipherText", cipherText,
                                        "operation", "DECRYPT")));
                    } catch (Exception e) {
                        return ServerResponse.badRequest()
                                .bodyValue(Map.of("error", e.getMessage()));
                    }
                });
    }

    // GET /api/history — lista todos los registros guardados
    public Mono<ServerResponse> history(ServerRequest request) {
        return ServerResponse.ok()
                .body(repository.findAll(), CipherRecord.class);
    }
}
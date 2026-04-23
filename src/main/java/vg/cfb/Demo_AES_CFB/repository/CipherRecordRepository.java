package vg.cfb.Demo_AES_CFB.repository;

import vg.cfb.Demo_AES_CFB.model.CipherRecord;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CipherRecordRepository
        extends ReactiveCrudRepository<CipherRecord, Long> {
    // Spring Data R2DBC genera los métodos CRUD reactivos automáticamente
    // Retornan Mono<T> y Flux<T> en lugar de tipos bloqueantes
}
package vg.cfb.Demo_AES_CFB.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import java.time.LocalDateTime;

@Table("cipher_record")
public class CipherRecord {

    @Id
    private Long id;

    private String plainText;
    private String cipherText;
    private String operation; // "ENCRYPT" o "DECRYPT"
    private LocalDateTime createdAt;

    // Constructor, getters y setters

    public CipherRecord() {
    }

    public CipherRecord(String plainText, String cipherText,
            String operation, LocalDateTime createdAt) {
        this.plainText = plainText;
        this.cipherText = cipherText;
        this.operation = operation;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getPlainText() {
        return plainText;
    }

    public String getCipherText() {
        return cipherText;
    }

    public String getOperation() {
        return operation;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setPlainText(String plainText) {
        this.plainText = plainText;
    }

    public void setCipherText(String cipherText) {
        this.cipherText = cipherText;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
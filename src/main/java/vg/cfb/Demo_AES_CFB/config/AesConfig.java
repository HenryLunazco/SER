package vg.cfb.Demo_AES_CFB.config;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

@Configuration
public class AesConfig {

    @Value("${aes.secret-key}")
    private String secretKey;

    @Value("${aes.iv}")
    private String iv;

    @Bean
    public SecretKey aesSecretKey() {
        return new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "AES");
    }

    @Bean
    public IvParameterSpec aesIv() {
        return new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8));
    }
}
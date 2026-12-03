package com.myspace.payment_gateway.commonlib.config;

import org.springframework.security.crypto.encrypt.AesBytesEncryptor;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;

import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

public class AesEncryptionConfig {

    public BytesEncryptor masterKeyEncryptor(String masterKey) {
        byte[] masterKeyBytes = Base64.getDecoder().decode(masterKey);

        SecretKeySpec decKey = new SecretKeySpec(masterKeyBytes, "AES");
        return new AesBytesEncryptor(
                decKey,
                KeyGenerators.secureRandom(12),
                AesBytesEncryptor.CipherAlgorithm.GCM
        );
    }
}

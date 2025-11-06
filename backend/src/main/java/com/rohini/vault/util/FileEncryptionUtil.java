package com.rohini.vault.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * File Encryption Utility
 * Provides AES-256-GCM encryption and decryption for files
 */
@Component
public class FileEncryptionUtil {
    
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int TAG_LENGTH_BIT = 128;
    private static final int IV_LENGTH_BYTE = 12;
    private static final int KEY_LENGTH_BYTE = 32; // 256 bits
    
    @Value("${jwt.secret}")
    private String secret;
    
    /**
     * Encrypt file data using AES-256-GCM
     * 
     * @param data Original file bytes
     * @return Encrypted data with IV prepended [IV(12 bytes) + Encrypted Data]
     */
    public byte[] encrypt(byte[] data) throws Exception {
        SecretKeySpec secretKey = getSecretKey();
        
        // Generate random Initialization Vector (IV)
        byte[] iv = new byte[IV_LENGTH_BYTE];
        SecureRandom random = new SecureRandom();
        random.nextBytes(iv);
        
        // Initialize cipher for encryption
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        GCMParameterSpec parameterSpec = new GCMParameterSpec(TAG_LENGTH_BIT, iv);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, parameterSpec);
        
        // Encrypt the data
        byte[] encryptedData = cipher.doFinal(data);
        
        // Combine IV and encrypted data: [IV][Encrypted Data]
        byte[] encryptedDataWithIv = new byte[IV_LENGTH_BYTE + encryptedData.length];
        System.arraycopy(iv, 0, encryptedDataWithIv, 0, IV_LENGTH_BYTE);
        System.arraycopy(encryptedData, 0, encryptedDataWithIv, IV_LENGTH_BYTE, encryptedData.length);
        
        return encryptedDataWithIv;
    }
    
    /**
     * Decrypt file data using AES-256-GCM
     * 
     * @param encryptedDataWithIv Encrypted data with IV prepended
     * @return Decrypted original file bytes
     */
    public byte[] decrypt(byte[] encryptedDataWithIv) throws Exception {
        SecretKeySpec secretKey = getSecretKey();
        
        // Extract IV from first 12 bytes
        byte[] iv = new byte[IV_LENGTH_BYTE];
        System.arraycopy(encryptedDataWithIv, 0, iv, 0, IV_LENGTH_BYTE);
        
        // Extract encrypted data (remaining bytes)
        byte[] encryptedData = new byte[encryptedDataWithIv.length - IV_LENGTH_BYTE];
        System.arraycopy(encryptedDataWithIv, IV_LENGTH_BYTE, encryptedData, 0, encryptedData.length);
        
        // Initialize cipher for decryption
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        GCMParameterSpec parameterSpec = new GCMParameterSpec(TAG_LENGTH_BIT, iv);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, parameterSpec);
        
        // Decrypt the data
        return cipher.doFinal(encryptedData);
    }
    
    /**
     * Get the secret key for AES encryption
     * Derives a 32-byte key from the JWT secret
     */
    private SecretKeySpec getSecretKey() {
        try {
            // Decode base64 secret or use it directly
            byte[] keyBytes = Base64.getDecoder().decode(secret);
            
            // Ensure key is exactly 32 bytes for AES-256
            if (keyBytes.length < KEY_LENGTH_BYTE) {
                byte[] paddedKey = new byte[KEY_LENGTH_BYTE];
                System.arraycopy(keyBytes, 0, paddedKey, 0, Math.min(keyBytes.length, KEY_LENGTH_BYTE));
                keyBytes = paddedKey;
            } else if (keyBytes.length > KEY_LENGTH_BYTE) {
                byte[] truncatedKey = new byte[KEY_LENGTH_BYTE];
                System.arraycopy(keyBytes, 0, truncatedKey, 0, KEY_LENGTH_BYTE);
                keyBytes = truncatedKey;
            }
            
            return new SecretKeySpec(keyBytes, 0, KEY_LENGTH_BYTE, "AES");
        } catch (IllegalArgumentException e) {
            // If not base64, use the string directly
            byte[] keyBytes = secret.getBytes();
            byte[] paddedKey = new byte[KEY_LENGTH_BYTE];
            System.arraycopy(keyBytes, 0, paddedKey, 0, Math.min(keyBytes.length, KEY_LENGTH_BYTE));
            return new SecretKeySpec(paddedKey, "AES");
        }
    }
}








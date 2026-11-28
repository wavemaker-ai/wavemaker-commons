/*******************************************************************************
 * Copyright (C) 2022-2023 WaveMaker, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 ******************************************************************************/

package com.wavemaker.commons.crypto;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.AlgorithmParameterSpec;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.Mac;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import com.wavemaker.commons.WMRuntimeException;

public class CryptoUtils {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private static final String ENCRYPTION_ALG = "AES/GCM/NoPadding";

    private static final String SECRET_KEY_SPEC_ALGORITHM = "AES";
    private static final int GCM_IV_LENGTH = 12;

    private static final int KEY_LENGTH = 32;
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final byte[] MASTER_KEY_INFO = "wavemaker-master-key".getBytes(StandardCharsets.UTF_8);
    private static final byte[] CONTEXT_KEY_INFO = "wavemaker-context-key".getBytes(StandardCharsets.UTF_8);

    private CryptoUtils() {
    }

    public static String encrypt(String key, String plaintext) {
        return encrypt(key.getBytes(StandardCharsets.UTF_8), plaintext);
    }

    private static String encrypt(byte[] key, String plaintext) {
        SecretKeySpec secretKeySpec = new SecretKeySpec(key, SECRET_KEY_SPEC_ALGORITHM);
        byte[] iv = new byte[GCM_IV_LENGTH];
        SECURE_RANDOM.nextBytes(iv);
        GCMParameterSpec parameterSpec = new GCMParameterSpec(128, iv);
        try {
            Cipher cipher = Cipher.getInstance(ENCRYPTION_ALG);
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, parameterSpec);

            byte[] cipherText = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            ByteBuffer byteBuffer = ByteBuffer.allocate(iv.length + cipherText.length);
            byteBuffer.put(iv);
            byteBuffer.put(cipherText);
            return Base64.getEncoder().encodeToString(byteBuffer.array());
        } catch (NoSuchAlgorithmException | NoSuchPaddingException | InvalidKeyException | InvalidAlgorithmParameterException |
                 IllegalBlockSizeException | BadPaddingException e) {
            throw new WMRuntimeException(e);
        }
    }

    public static String decrypt(String key, String encryptedText) {
        return decrypt(key.getBytes(StandardCharsets.UTF_8), encryptedText);
    }

    private static String decrypt(byte[] key, String encryptedText) {
        SecretKeySpec secretKeySpec = new SecretKeySpec(key, SECRET_KEY_SPEC_ALGORITHM);
        byte[] cipherMessage = Base64.getDecoder().decode(encryptedText);
        AlgorithmParameterSpec gcmParameterSpec = new GCMParameterSpec(128, cipherMessage, 0, GCM_IV_LENGTH);
        try {
            final Cipher cipher = Cipher.getInstance(ENCRYPTION_ALG);
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, gcmParameterSpec);
            byte[] plainText = cipher.doFinal(cipherMessage, GCM_IV_LENGTH, cipherMessage.length - GCM_IV_LENGTH);
            return new String(plainText, StandardCharsets.UTF_8);
        } catch (NoSuchAlgorithmException | NoSuchPaddingException | InvalidKeyException | InvalidAlgorithmParameterException |
                 IllegalBlockSizeException | BadPaddingException e) {
            throw new WMRuntimeException(e);
        }
    }

    public static byte[] deriveMasterKey(byte[] keyA, byte[] keyB) {
        requireKey(keyA, "keyA");
        requireKey(keyB, "keyB");
        return expand(hmac(keyA, keyB), MASTER_KEY_INFO);
    }

    public static String encryptWithContext(byte[] masterKey, String context, String plaintext) {
        if (plaintext == null) {
            throw new WMRuntimeException("Value to encrypt must not be null");
        }
        return encrypt(deriveContextKey(masterKey, context), plaintext);
    }

    public static String decryptWithContext(byte[] masterKey, String context, String encryptedText) {
        if (encryptedText == null) {
            throw new WMRuntimeException("Encrypted value must not be null");
        }
        byte[] contextKey = deriveContextKey(masterKey, context);
        try {
            return decrypt(contextKey, encryptedText);
        } catch (IllegalArgumentException e) {
            throw new WMRuntimeException("Encrypted value is malformed", e);
        } catch (WMRuntimeException e) {
            throw new WMRuntimeException("Unable to decrypt the value with the given key and context", e);
        }
    }

    private static void requireKey(byte[] key, String name) {
        if (key == null || key.length == 0) {
            throw new WMRuntimeException(name + " must not be empty");
        }
        if (key.length != KEY_LENGTH) {
            throw new WMRuntimeException(name + " must be exactly " + KEY_LENGTH + " bytes");
        }
    }

    private static byte[] deriveContextKey(byte[] masterKey, String context) {
        requireKey(masterKey, "masterKey");
        if (context == null || context.isEmpty()) {
            throw new WMRuntimeException("Encryption context must not be empty");
        }
        return expand(hmac(context.getBytes(StandardCharsets.UTF_8), masterKey), CONTEXT_KEY_INFO);
    }

    private static byte[] expand(byte[] pseudoRandomKey, byte[] info) {
        byte[] input = Arrays.copyOf(info, info.length + 1);
        input[info.length] = 1;
        return hmac(pseudoRandomKey, input);
    }

    private static byte[] hmac(byte[] key, byte[] data) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(key, HMAC_ALGORITHM));
            return mac.doFinal(data);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new WMRuntimeException(e);
        }
    }
}

package edu.pacific.comp55.peercord.http.api.application;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.KeySpec;
import java.util.Base64;

public class peercordEncryption {
	private static SecretKey key;
    private final int DATA_LENGTH = 128;
    private Cipher encryptionCipher;
    
    public void init(String pass) throws Exception {
        /*KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(KEY_SIZE);
        key = keyGenerator.generateKey(); //generates a 128 byte key, can be 128, 192, or 256 byte key. */
    	SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
    	char[] password = pass.toCharArray();
		PBEKeySpec thing = new PBEKeySpec(password, "salt".getBytes(), 65536, DATA_LENGTH);
    	SecretKey tmp = factory.generateSecret(thing);
    	key = new SecretKeySpec(tmp.getEncoded(), "AES");
        
    }
    
    public SecretKey getKey() {
    	return key;
    }
    public Cipher getCipher() {
    	return encryptionCipher;
    }
    public int getLength() {
    	return this.DATA_LENGTH;
    }
    public void setCipher() throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException {
    	encryptionCipher = Cipher.getInstance("AES/GCM/NoPadding");
        encryptionCipher.init(Cipher.ENCRYPT_MODE, key);
    }
}

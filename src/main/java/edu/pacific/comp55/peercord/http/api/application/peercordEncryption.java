package edu.pacific.comp55.peercord.http.api.application;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

import com.google.gson.Gson;

import java.io.File;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.KeySpec;
import java.util.Arrays;
import java.util.Base64;


public class peercordEncryption {
	private SecretKey key;
    private final int DATA_LENGTH = 128;
    private Cipher encryptionCipher;
    private String pass;
    private String salt;
    
    public void init(String pass, String salt) throws Exception {
    	this.pass = pass;
    	SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
    	char[] password = this.pass.toCharArray();
		PBEKeySpec thing = new PBEKeySpec(password, salt.getBytes(), 65536, DATA_LENGTH);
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
    public byte[] encrypt(String data, String salt) throws Exception {
    	peercordEncryption encrypter = new peercordEncryption();
    	encrypter.init("password", salt);
        byte[] dataInBytes = data.getBytes();
        Cipher encryptionCipher = Cipher.getInstance("AES/GCM/NoPadding");
        encryptionCipher.init(Cipher.ENCRYPT_MODE, encrypter.getKey());
        byte[] cipherText = encryptionCipher.doFinal(dataInBytes);
        
        byte[] encrypted = new byte[12 + cipherText.length];
        System.arraycopy(encryptionCipher.getIV(), 0, encrypted, 0, 12);
        System.arraycopy(cipherText, 0, encrypted, 12, cipherText.length);
        return encrypted;
    }
    public String decrypt(byte[] data, String salt) throws Exception{
    	peercordEncryption encrypter = new peercordEncryption();
    	encrypter.init("password", salt);
    	encrypter.setCipher();
    	byte[] ivHeader = Arrays.copyOfRange(data, 0, 12);
    	byte[] dataReal = Arrays.copyOfRange(data, 12, data.length);
    	Cipher decryptionCipher = Cipher.getInstance("AES/GCM/NoPadding");
    	GCMParameterSpec spec = new GCMParameterSpec(encrypter.getLength(), ivHeader);
    	decryptionCipher.init(Cipher.DECRYPT_MODE, encrypter.getKey(), spec);
    	byte[] decryptedBytes = decryptionCipher.doFinal(dataReal);
    	return new String(decryptedBytes);
    }
    public void save() {
    	Gson gson = new Gson();
    	//File inputFile = new File(args[0]);
        //File outputFile = new File(args[1]);

    }

}

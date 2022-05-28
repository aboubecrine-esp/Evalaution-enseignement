package com.eva.evaluationens.helper;


import java.io.UnsupportedEncodingException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
// ####################################################[-_-] Minu [-_-] ####################################################//

public class CryptageHelper {
public static String encrypteMSG(String msg) {
	String S=""; 
	try {
         KeyGenerator keyGen = KeyGenerator.getInstance("DES");
         SecretKey secretKey = keyGen.generateKey();

	     String algorithme = secretKey.getAlgorithm();
	     String cle="fffe7bd8";
	     secretKey = new SecretKeySpec(cle.getBytes("UTF-8"), algorithme);

	     S=encrypte(secretKey, "DES", msg);
	      
	    } catch (Exception e) {
	      System.out.println("Erreur " + e);
	    }
	 return S;
}
  public static String decrypteMSG(String msg) {
	  String S=""; 
		try {
	         KeyGenerator keyGen = KeyGenerator.getInstance("DES");
	         SecretKey secretKey = keyGen.generateKey();

		     String algorithme = secretKey.getAlgorithm();
		     String cle="fffe7bd8";
		      secretKey = new SecretKeySpec(cle.getBytes("UTF-8"), algorithme);

		     S=decrypte(secretKey, "DES", msg);
		      
		    } catch (Exception e) {
		      System.out.println("Erreur " + e);
		    }
		 return S;
  }

  
  public static String encrypte(SecretKey secretKey, String transformation,
      String message) throws NoSuchAlgorithmException, NoSuchPaddingException,
  InvalidKeyException, IllegalBlockSizeException, BadPaddingException,
  InvalidAlgorithmParameterException, UnsupportedEncodingException{
	  char [] crypted;
	   Cipher desCipher = Cipher.getInstance(transformation);
	    desCipher.init(Cipher.ENCRYPT_MODE, secretKey);
	    byte[] byteCipherText = desCipher.doFinal(message.getBytes("UTF-8"));
	 crypted = new char [byteCipherText.length];
	 for(int i=0;i<byteCipherText.length;i++) {
		 crypted[i]=(char) byteCipherText[i];
     }
	
	 String msg =  "";
     char[] ch = crypted;
     for(int i=0;i<ch.length;i++) {
   	  msg+=Character.toString(ch[i]);
     }
	 return msg;
	
  
  }
  public static String decrypte(SecretKey secretKey, String transformation,
	      String message) throws NoSuchAlgorithmException, NoSuchPaddingException,
  InvalidKeyException, IllegalBlockSizeException, BadPaddingException,
  InvalidAlgorithmParameterException {
	   
	  char[] ch2 =new char[message.length()];
      for(int i=0;i<ch2.length;i++) {
    	  ch2[i]=message.charAt(i);
      }
	  
	  byte[] byteCipherText = new byte [ch2.length];
	       for(int i=0;i<ch2.length;i++) {
	    	   byteCipherText[i]=(byte) ch2[i];
	       }
	  
	  Cipher desCipher = Cipher.getInstance(transformation);
	  desCipher.init(Cipher.DECRYPT_MODE, secretKey, desCipher.getParameters());
	    byte[] byteDecryptedText = desCipher.doFinal(byteCipherText);
	    String textDecrypted = new String(byteDecryptedText);
    return textDecrypted;  
  }
}
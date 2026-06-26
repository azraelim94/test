package com.lightning.digital.login.utils;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PassUtils {
  private static final Logger log = LoggerFactory.getLogger(PassUtils.class);
  
  public static String encodePassword(String password) {
    try {
      MessageDigest messageDiegest = MessageDigest.getInstance("SHA-1");
      messageDiegest.update(password.getBytes("UTF-8"));
      return Base64.getEncoder().encodeToString(messageDiegest.digest());
    } catch (NoSuchAlgorithmException e) {
      log.error("Exception while encoding password");
      throw new Error(e);
    } catch (UnsupportedEncodingException e) {
      log.error("Exception while encoding password");
      throw new Error(e);
    } 
  }
  
  public static String passKey(String key) {
    try {
      MessageDigest messageDiegest = MessageDigest.getInstance("SHA-1");
      messageDiegest.update(key.getBytes("UTF-16le"));
      return Base64.getEncoder().encodeToString(messageDiegest.digest());
    } catch (NoSuchAlgorithmException e) {
      log.error("Exception while encoding passKey");
      throw new Error(e);
    } catch (UnsupportedEncodingException e) {
      log.error("Exception while encoding passKey");
      throw new Error(e);
    } 
  }
}

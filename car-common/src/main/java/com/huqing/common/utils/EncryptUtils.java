package com.huqing.common.utils;

import com.huqing.common.exceptions.UnexpectedException;
import org.apache.commons.codec.binary.Hex;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;

/**
 * @Description 加密工具类
 * @Author huqing
 * @Date 2025/5/28 17:57
 **/
public class EncryptUtils {

    public static String hexMD5(String value) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("MD5");
            messageDigest.reset();
            messageDigest.update(value.getBytes("utf-8"));
            byte[] digest = messageDigest.digest();
            return byteToHexString(digest);
        } catch (Exception e) {
            throw new UnexpectedException(e);
        }
    }

    public static String hmacSHA256Encrypt(String encryptKey, String encryptText) throws Exception {
        byte[] data = encryptKey.getBytes("utf-8");
        SecretKey secretKey = new SecretKeySpec(data, "HmacSHA256");
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(secretKey);
        byte[] text = encryptText.getBytes("utf-8");
        return byteToHexString(mac.doFinal(text));
    }

    public static String byteToHexString(byte[] bytes) {
        return String.valueOf(Hex.encodeHex(bytes));
    }
}

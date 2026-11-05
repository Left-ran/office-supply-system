package com.office.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5 加密工具类
 * 用户密码以 MD5 摘要形式存储，登录时对明文做同样运算后比对
 */
public class MD5Util {

    private static final char[] HEX_DIGITS = "0123456789abcdef".toCharArray();

    /**
     * 对字符串进行 MD5 加密，返回 32 位小写十六进制字符串
     */
    public static String md5(String text) {
        if (text == null) {
            text = "";
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] bytes = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(HEX_DIGITS[(b >> 4) & 0x0f]).append(HEX_DIGITS[b & 0x0f]);
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 加密失败", e);
        }
    }

    /**
     * 校验明文密码与加密后的密文是否一致
     */
    public static boolean verify(String plainText, String cipherText) {
        return md5(plainText).equalsIgnoreCase(cipherText);
    }
}

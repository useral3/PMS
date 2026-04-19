package org.example.back_end.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class MD5Util {
    
    public static String encrypt(String str) {
        if (str == null || str.length() == 0) {
            throw new IllegalArgumentException("字符串不能为空");
        }
        
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(str.getBytes("UTF-8"));
            byte[] digest = md.digest();
            
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b & 0xff));
            }
            
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("MD5算法不可用", e);
        }
    }
    
    public static void main(String[] args) {
        System.out.println(encrypt("123456")); // 测试加密
    }
}
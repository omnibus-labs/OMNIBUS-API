package com.omnibus.core;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import com.omnibus.infrastructure.exception.InternalServerErrorException;

public class Sha256Provider {

    public static String encrypt(final String data){
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.reset();

            byte[] bytes = md.digest(data.getBytes(StandardCharsets.UTF_8));

            StringBuffer sb = new StringBuffer();
            for(byte b: bytes){
                sb.append(String.format("%02x", b));
            }

            return sb.toString();
        } catch (Exception exception) {
            throw new InternalServerErrorException("암호화 중 오류가 발생했습니다");
        }
    }
}

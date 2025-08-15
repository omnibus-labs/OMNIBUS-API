package com.omnibus.utils;

import java.security.SecureRandom;

public class RandomUtil {

    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";

    public static String createRandomSecureString(final Integer number){
        SecureRandom secureRandom = new SecureRandom();
        StringBuffer sb = new StringBuffer();

        for(int a=0; a<number; a++){
            int index = secureRandom.nextInt(ALPHABET.length());
            sb.append(ALPHABET.charAt(index));
        }

        return sb.toString();
    }

    public static Double createRandomSecureDouble(final Integer number){
        return new SecureRandom().nextDouble((double)number);
    }

    public static Integer createRandomSecureInteger(final Integer number){
        return new SecureRandom().nextInt(number);
    }

    public static Long createRandomSecureLong(final Integer number){
        return new SecureRandom().nextLong(Long.parseLong(number.toString()));
    }
}

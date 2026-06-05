package umonaz.omnibus.users.mapper;

import java.security.SecureRandom;

public class RandomSecureContextHolder {

    private static final String RANDOM_DATA = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";

    private static final ThreadLocal<SecureRandom> secureRandomTL = ThreadLocal.withInitial(() -> new SecureRandom());

    private static final Integer ISSUE_NUMBER = 5;

    public static String generateRandomSecureContext() {
        StringBuffer sb = new StringBuffer();

        for (int a = 0; a < ISSUE_NUMBER; a++) {
            int index = secureRandomTL.get().nextInt(RANDOM_DATA.length());
            sb.append(RANDOM_DATA.charAt(index));
        }

        return sb.toString();
    }
}

package user.ids;

import java.security.SecureRandom;
import java.util.UUID;
import lombok.Getter;

@Getter
public enum UserIds {

    USER_TEST_1("user-test-1"),
    USER_TEST_2("user-test-2"),
    USER_TEST_3("user-test-3"),
    USER_TEST_4("user-test-4"),
    USER_TEST_5("user-test-5"),
    USER_TEST_6("user-test-6"),
    USER_TEST_7("user-test-7"),
    USER_TEST_8("user-test-8"),
    USER_TEST_9("user-test-9"),
    USER_TEST_10("user-test-10");

    private final String userName;

    private final UUID userId;

    UserIds(final String userName) {
        this.userId = UUID.randomUUID();
        this.userName = userName;
    }

    public static UserIds getRandomUser(){
        SecureRandom random = new SecureRandom();
        UserIds[] values = UserIds.values();
        return values[random.nextInt(values.length)];
    }
}

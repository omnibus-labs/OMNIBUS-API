package umonaz.omnibus.users.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.entity.Users;

@DisplayName("UserResponse — 타인 조회 응답의 개인정보 마스킹")
class UserResponseTest {

    private static final String MASKED = "정보 보호를 위해 제공하지 않습니다.(추후 제공)";

    private static Users user() {
        return Users.builder()
                .id(UUID.randomUUID())
                .name("홍길동")
                .birthdate(LocalDate.of(1994, 3, 17))
                .phoneNumber("01012345678")
                .gender(Gender.MALE)
                .userCode("APPLE-0042")
                .build();
    }

    @Test
    @DisplayName("생년월일을 그대로 내려주지 않는다")
    void masksBirthdate() {
        final UserResponse response = UserResponse.of(user());

        assertThat(response.getBirthdate()).isEqualTo(MASKED);
        assertThat(response.getBirthdate())
                .doesNotContain("1994")
                .doesNotContain("03")
                .doesNotContain("17");
    }

    @Test
    @DisplayName("이름과 연락처도 계속 가린다")
    void masksNameAndPhoneNumber() {
        final UserResponse response = UserResponse.of(user());

        assertThat(response.getName()).isEqualTo(MASKED);
        assertThat(response.getPhoneNumber()).isEqualTo(MASKED);
    }

    @Test
    @DisplayName("성별과 고유번호는 그대로 내려준다")
    void keepsGenderAndUserCode() {
        final UserResponse response = UserResponse.of(user());

        assertThat(response.getGender()).isEqualTo("남자");
        assertThat(response.getUserCode()).isEqualTo("APPLE-0042");
    }
}

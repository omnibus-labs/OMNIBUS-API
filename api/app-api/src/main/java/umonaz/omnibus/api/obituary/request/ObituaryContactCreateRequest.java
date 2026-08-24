package umonaz.omnibus.api.obituary.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.regex.Pattern;
import org.springframework.util.StringUtils;
import umonaz.omnibus.common.CrudGroup.Create;

/**
 * 부고 연락처 추가 요청.
 *
 * <p>대상은 두 갈래다. 아직 아우나를 쓰지 않는 사람은 전화번호로, 회원은 고유번호로 지정한다. 둘을 함께 보내면 어느 쪽으로 부고를 보낼지 정해지지 않아
 * 거부한다. 회원이라도 번호를 함께 저장하지 않는 것은, 그 번호가 NICE 재인증으로 바뀌면 복사본이 낡기 때문이다.
 *
 * <p>전화번호는 숫자만 남겨 저장한다. 앱이 연락처 앱에서 그대로 넘기면 {@code 010-1234-5678} 로, 직접 입력하면
 * {@code 01012345678} 로 온다. 형태를 통일해 두지 않으면 같은 사람이 서로 다른 두 행이 되어 중복 유니크 키가 무의미해진다.
 */
public record ObituaryContactCreateRequest(
        @Schema(description = "수신자 이름", example = "이민준", requiredMode = Schema.RequiredMode.REQUIRED)
                @NotBlank(message = "수신자 이름은 필수입니다.", groups = Create.class)
                @Size(max = 50, message = "수신자 이름은 50자를 넘을 수 없습니다.", groups = Create.class)
                String name,
        @Schema(
                        description = "비회원 연락처. 하이픈은 있어도 되고 없어도 된다. userCode 와 상호 배타",
                        example = "010-1234-5678",
                        nullable = true)
                String phoneNumber,
        @Schema(description = "아우나 회원 고유번호. phoneNumber 와 상호 배타", example = "EUGENE-0001", nullable = true)
                @Size(max = 20, message = "고유번호 형식이 아닙니다.", groups = Create.class)
                String userCode) {

    /** 국내 휴대폰 번호. 숫자만 남긴 형태로 검사한다. */
    private static final Pattern MOBILE_NUMBER = Pattern.compile("^01[016789][0-9]{7,8}$");

    private static final Pattern NON_DIGIT = Pattern.compile("[^0-9]");

    @JsonIgnore
    @AssertTrue(message = "phoneNumber 와 userCode 중 하나만 지정해야 합니다.", groups = Create.class)
    public boolean isExactlyOneContactPresent() {
        return StringUtils.hasText(phoneNumber) ^ StringUtils.hasText(userCode);
    }

    @JsonIgnore
    @AssertTrue(message = "휴대폰 번호 형식이 아닙니다.", groups = Create.class)
    public boolean isPhoneNumberWellFormed() {
        return !StringUtils.hasText(phoneNumber)
                || MOBILE_NUMBER.matcher(toPhoneNumber()).matches();
    }

    public String toName() {
        return StringUtils.hasText(name) ? name.trim() : null;
    }

    /** 숫자만 남긴 전화번호. 고유번호로 추가하는 요청이면 {@code null}. */
    public String toPhoneNumber() {
        return StringUtils.hasText(phoneNumber) ? NON_DIGIT.matcher(phoneNumber).replaceAll("") : null;
    }

    /** 고유번호. 전화번호로 추가하는 요청이면 {@code null}. */
    public String toUserCode() {
        return StringUtils.hasText(userCode) ? userCode.trim() : null;
    }
}

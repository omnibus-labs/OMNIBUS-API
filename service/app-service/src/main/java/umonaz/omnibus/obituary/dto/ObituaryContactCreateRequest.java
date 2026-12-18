package umonaz.omnibus.obituary.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.regex.Pattern;
import org.springframework.util.StringUtils;
import umonaz.omnibus.common.CrudGroup.Create;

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

    public String toPhoneNumber() {
        return StringUtils.hasText(phoneNumber) ? NON_DIGIT.matcher(phoneNumber).replaceAll("") : null;
    }

    public String toUserCode() {
        return StringUtils.hasText(userCode) ? userCode.trim() : null;
    }
}

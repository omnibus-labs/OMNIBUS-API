package umonaz.omnibus.api.obituary.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.obituary.projection.ObituaryContactView;
import umonaz.omnibus.utils.KstTime;

/**
 * 주소록 항목 응답.
 *
 * <p>{@code phoneNumber} 와 {@code member} 는 정확히 하나만 채워진다. 비회원은 번호로, 회원은 사용자로 식별한다.
 *
 * <p>이름은 마스킹하지 않는다. 본인이 직접 적어 넣은 이름이라 이미 아는 정보이고, 가리면 목록에서 누구를 지우는지 분간할 수 없다.
 */
@Getter
@RequiredArgsConstructor
@Builder
public final class ObituaryContactResponse {

    /**
     * 등록 시각 형식.
     *
     * <p>{@code LocalDateTime#toString()} 은 초가 0 이면 초를 지운다("10:00:00" 이 아니라 "10:00"). 같은 API 가
     * 값에 따라 길이가 다른 문자열을 내보내면 클라이언트 파서가 한쪽에서만 깨진다. 자리를 고정한다.
     *
     * <p>값은 KST 벽시계다. 존을 포맷터가 들고 있어 JVM 기본 타임존이 무엇이든 같은 문자열이 나간다.
     */
    private static final DateTimeFormatter CREATED_AT_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss").withZone(KstTime.ZONE);

    @Schema(description = "부고 연락처 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private final String id;

    @Schema(description = "수신자 이름", example = "이민준")
    private final String name;

    @Schema(description = "비회원 연락처. 숫자만 남긴 형태. 회원이면 null", example = "01012345678", nullable = true)
    private final String phoneNumber;

    @Schema(description = "아우나 회원일 때의 대상 사용자. 비회원이면 null", nullable = true)
    private final Member member;

    @Schema(description = "등록 시각", example = "2026-03-15T10:00:00")
    private final String createdAt;

    /**
     * 주소록 항목이 가리키는 아우나 회원.
     *
     * @param userId 대상 사용자 ID
     * @param userCode 회원가입 고유번호
     */
    public record Member(
            @Schema(description = "대상 사용자 ID", example = "550e8400-e29b-41d4-a716-446655440000") String userId,
            @Schema(description = "회원가입 고유번호", example = "EUGENE-0001") String userCode) {

        public static Member of(final ObituaryContactView.Member member) {
            return new Member(member.userId().toString(), member.userCode());
        }
    }

    public static ObituaryContactResponse of(final ObituaryContactView contact) {
        return ObituaryContactResponse.builder()
                .id(Objects.toString(contact.id(), null))
                .name(contact.name())
                .phoneNumber(contact.phoneNumber())
                .member(Objects.isNull(contact.member()) ? null : Member.of(contact.member()))
                .createdAt(
                        Objects.isNull(contact.createdAt())
                                ? null
                                : CREATED_AT_FORMAT.format(contact.createdAt().toInstant()))
                .build();
    }
}

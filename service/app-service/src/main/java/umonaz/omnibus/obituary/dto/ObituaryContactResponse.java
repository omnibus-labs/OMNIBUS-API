package umonaz.omnibus.obituary.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.obituary.projection.ObituaryContactView;
import umonaz.omnibus.utils.KstTime;

@Getter
@RequiredArgsConstructor
@Builder
public final class ObituaryContactResponse {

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

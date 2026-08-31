package umonaz.omnibus.api.postit.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

@RequiredArgsConstructor
@Builder
@Getter
public final class ArchivedPostItResponse {

    /** 포스트잇의 고유 ID */
    @JsonProperty(value = "id")
    private final String postitId;

    /** 작성자의 사용자 ID */
    private final String senderUserId;

    /** 작성자의 이름 */
    private final String senderUserName;

    /**
     * 작성자의 프로필 이미지 URL (nullable)
     *
     * <p>문 주인이 아니라 작성자를 본다. 이름·ID 와 같은 사람을 가리켜야 하는 필드이기도 하고, 목록 조회가 함께 읽어 두는 것도
     * 작성자 프로필이다. 주인 쪽을 보면 {@code open-in-view} 가 꺼진 상태에서 응답을 만들 때 세션이 이미 닫혀 있어,
     * 주인이 프로필을 등록한 문에서만 500 이 난다.
     */
    private final String senderUserProfileImageUrl;

    /** 포스트잇 내용 */
    private final String content;

    /** 포스트잇 색상 이름  */
    private final String color;

    public static ArchivedPostItResponse of(final PostIt postIt) {
        return ArchivedPostItResponse.builder()
                .postitId(postIt.getId().toString())
                .senderUserId(postIt.getAuthorUser().getId().toString())
                .senderUserName(postIt.getAuthorUser().getName().toString())
                .senderUserProfileImageUrl(
                        Objects.isNull(postIt.getAuthorUser().getImage())
                                ? null
                                : postIt.getAuthorUser().getImage().getFullURI())
                .content(postIt.getMessage())
                .color(postIt.getColor().getValue())
                .build();
    }
}

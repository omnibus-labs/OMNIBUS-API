package umonaz.omnibus.api.postit.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.domain.model.entity.Postit;

@RequiredArgsConstructor
@Builder
@Getter
public final class PostitResponse {

    /** 포스트잇의 고유 ID */
    @JsonProperty(value = "id")
    private final String postitId;

    /** 작성자의 사용자 ID */
    private final String senderUserId;

    /** 작성자의 이름 */
    private final String senderUserName;

    /** 작성자의 프로필 이미지 URL (nullable) */
    private final String senderUserProfileImageUrl;

    /** 포스트잇 내용 */
    private final String content;

    /** 포스트잇 색상 이름  */
    private final String color;

    public static PostitResponse of(final Postit postits) {
        return PostitResponse.builder()
                .postitId(postits.getId().toString())
                .senderUserId(postits.getAuthorUser().getId().toString())
                .senderUserName(postits.getAuthorUser().getName().toString())
                .senderUserProfileImageUrl(
                        Objects.isNull(postits.getOwnerDoor().getUser().getImage())
                                ? null
                                : postits.getOwnerDoor().getUser().getImage().getFullURI())
                .content(postits.getMessage())
                .color(postits.getColor().getValue())
                .build();
    }
}

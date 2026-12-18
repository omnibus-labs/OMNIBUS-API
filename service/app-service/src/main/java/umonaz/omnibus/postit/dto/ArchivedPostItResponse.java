package umonaz.omnibus.postit.dto;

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

    private final String senderUserProfileImageUrl;

    /** 포스트잇 내용 */
    private final String content;

    /** 포스트잇 색상 이름  */
    private final String color;

    private final Boolean visibleToPublic;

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
                .visibleToPublic(postIt.getVisibleToPublic())
                .build();
    }
}

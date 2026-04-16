package umonaz.omnibus.api.postit.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.domain.model.entity.Postit;

import java.util.Objects;

@RequiredArgsConstructor
@Builder
@Getter
public final class ArchivedPostitResponse {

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

    public static ArchivedPostitResponse of(final Postit postit){
        return ArchivedPostitResponse.builder()
                                     .postitId(postit.getId().toString())
                                     .senderUserId(postit.getAuthorUser().getId().toString())
                                     .senderUserName(postit.getAuthorUser().getName().toString())
                                     .senderUserProfileImageUrl(Objects.isNull(postit.getOwnerDoor().getUser().getImage())? null : postit.getOwnerDoor().getUser().getImage().getFullURI())
                                     .content(postit.getMessage())
                                     .color(postit.getColor().getValue())
                                     .build();
    }


}

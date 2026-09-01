package umonaz.omnibus.api.doodles.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.doodle.domain.model.entity.Doodles;
import umonaz.omnibus.utils.KstTime;

@Getter
@Builder
@RequiredArgsConstructor
public final class DoodlesResponse {

    @JsonProperty("id")
    private final String doodleId;

    private final String senderUserId;

    private final List<DoodleContentResponse> doodleResponses;

    private final String createdAt;

    public static DoodlesResponse of(final Doodles doodles) {
        return DoodlesResponse.builder()
                .doodleId(doodles.getId().toString())
                .senderUserId(doodles.getAuthorUser().getId().toString())
                .doodleResponses(DoodleContentResponse.of(doodles.getDoodleContents()))
                .createdAt(KstTime.iso(doodles.getCreatedAt()))
                .build();
    }
}

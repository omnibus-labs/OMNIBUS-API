package umonaz.omnibus.api.doodles.response;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.doodle.domain.model.entity.Doodles;

@Getter
@Builder
@RequiredArgsConstructor
public final class DoodlesResponse {

    @JsonProperty("id")
    private final String doodleId;

    private final String senderUserId;

    private final List<DoodleContentResponse> doodleResponses;

    private final String createdAt;

    public static DoodlesResponse of(final Doodles doodles){
        return DoodlesResponse.builder()
                              .doodleId(doodles.getId().toString())
                              .senderUserId(doodles.getAuthorUser().getId().toString())
                              .doodleResponses(DoodleContentResponse.of(doodles.getDoodleContents()))
                              .createdAt(doodles.getCreatedAt().toString())
                              .build();
    }
}
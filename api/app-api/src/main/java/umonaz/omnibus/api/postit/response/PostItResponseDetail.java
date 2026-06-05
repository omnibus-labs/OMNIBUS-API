package umonaz.omnibus.api.postit.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

@Getter
@Builder
@RequiredArgsConstructor
public final class PostItResponseDetail {

    @JsonProperty(value = "active")
    private final List<ActivePostItResponse> activePostIts;

    @JsonProperty(value = "archived")
    private final List<ArchivedPostItResponse> archivedPostIts;

    public static PostItResponseDetail of(final List<PostIt> postIts) {
        final List<ActivePostItResponse> activePostIts = new ArrayList<ActivePostItResponse>();
        final List<ArchivedPostItResponse> archivedPostIts = new ArrayList<ArchivedPostItResponse>();

        postIts.forEach(postIt -> {
            switch (postIt.getStatus()) {
                case ACTIVE -> {
                    activePostIts.add(ActivePostItResponse.of(postIt));
                }
                case ARCHIVED -> {
                    archivedPostIts.add(ArchivedPostItResponse.of(postIt));
                }
                default -> {}
            }
        });

        return PostItResponseDetail.builder()
                .activePostIts(activePostIts)
                .archivedPostIts(archivedPostIts)
                .build();
    }
}

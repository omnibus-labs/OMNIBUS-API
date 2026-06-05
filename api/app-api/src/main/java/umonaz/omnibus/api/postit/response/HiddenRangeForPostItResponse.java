package umonaz.omnibus.api.postit.response;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.domain.model.vo.HiddenRange;

@RequiredArgsConstructor
@Getter
@Builder
public final class HiddenRangeForPostItResponse {

    private final Integer start;

    private final Integer end;

    public static HiddenRangeForPostItResponse of(HiddenRange hiddenRange) {
        return HiddenRangeForPostItResponse.builder()
                .start(hiddenRange.getStart())
                .end(hiddenRange.getEnd())
                .build();
    }
}

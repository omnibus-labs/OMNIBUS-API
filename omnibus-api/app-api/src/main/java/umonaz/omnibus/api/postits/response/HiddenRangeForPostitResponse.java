package umonaz.omnibus.api.postits.response;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postit.domain.model.vo.HiddenRange;

@RequiredArgsConstructor
@Getter
@Builder
public final class HiddenRangeForPostitResponse {

    private final Integer start;

    private final Integer end;

    public static HiddenRangeForPostitResponse of(
        HiddenRange hiddenRange
    ){
        return HiddenRangeForPostitResponse.builder()
                                           .start( hiddenRange.getStart() )
                                           .end( hiddenRange.getEnd() )
                                           .build();
    }
}

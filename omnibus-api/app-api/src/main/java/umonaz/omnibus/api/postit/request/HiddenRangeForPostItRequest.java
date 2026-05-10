package umonaz.omnibus.api.postit.request;

import lombok.Builder;
import umonaz.omnibus.postit.domain.command.param.HiddenRangeParam;

@Builder
public record HiddenRangeForPostItRequest(Integer start, Integer end) {

    public HiddenRangeParam toParam() {
        return HiddenRangeParam.builder().start(start).end(end).build();
    }
}

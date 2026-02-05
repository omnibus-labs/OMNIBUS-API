package umonaz.omnibus.api.postits.request;

import lombok.Builder;
import umonaz.omnibus.postit.domain.command.param.HiddenRangeParam;

@Builder
public record HiddenRangeForPostitRequest(
    Integer start,
    Integer end
) {

    public HiddenRangeParam toParam(){
        return HiddenRangeParam.builder()
                               .start(start)
                               .end(end)
                               .build();  
    }
} 

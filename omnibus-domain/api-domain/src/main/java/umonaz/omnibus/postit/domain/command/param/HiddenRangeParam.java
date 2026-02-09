package umonaz.omnibus.postit.domain.command.param;

import lombok.Builder;
import umonaz.omnibus.postit.domain.model.vo.HiddenRange;

@Builder
public record HiddenRangeParam(

    Integer start,

    Integer end
) {

    public HiddenRange toEntity(){
        return HiddenRange.builder()
                          .start(start)
                          .end(end)
                          .build();
    }
} 

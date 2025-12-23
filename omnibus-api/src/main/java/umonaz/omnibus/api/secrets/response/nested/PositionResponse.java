package umonaz.omnibus.api.secrets.response.nested;

import lombok.Builder;
import umonaz.omnibus.secrets.rdb.core.vo.Position;

@Builder
public record PositionResponse(
    Double dx,

    Double dy
) {

    public static PositionResponse of(Position position){
        return PositionResponse.builder()
                               .dx(position.getDx())
                               .dy(position.getDy())
                               .build();
    }
} 

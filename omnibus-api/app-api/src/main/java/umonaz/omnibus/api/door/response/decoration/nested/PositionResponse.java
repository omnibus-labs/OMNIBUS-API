package umonaz.omnibus.api.door.response.decoration.nested;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.door.rdb.core.vo.decoration.Position;

@Getter
@RequiredArgsConstructor
@Builder
public final class PositionResponse {

    @JsonProperty("x")
    private final Double dx;

    @JsonProperty("y")
    private final Double dy;
    
    public static PositionResponse of(final Position position){
        return PositionResponse.builder()
                               .dx(position.getDx())
                               .dy(position.getDy())
                               .build();
    }
}

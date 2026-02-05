package umonaz.omnibus.api.postits.response;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.postits.domain.model.vo.Position;

@RequiredArgsConstructor
@Getter
@Builder
public final class PositionResponse {

    private final Double dx;

    private final Double dy;

    public static PositionResponse of(Position position){
        return PositionResponse.builder()
                               .dx(position.getDx())
                               .dy(position.getDy())
                               .build();
    }
}

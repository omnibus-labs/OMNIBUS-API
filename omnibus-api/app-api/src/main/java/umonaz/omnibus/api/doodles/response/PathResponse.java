package umonaz.omnibus.api.doodles.response;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.doodle.domain.model.vo.Path;

@Getter
@Builder
@RequiredArgsConstructor
public final class PathResponse {

    private final Double dx;

    private final Double dy;

    public static PathResponse of( final Path path){
        return PathResponse.builder()
                           .dx(path.getDx())
                           .dy(path.getDy())
                           .build();
    }
}

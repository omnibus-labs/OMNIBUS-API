package umonaz.omnibus.api.doodles.response;

import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.doodle.domain.model.vo.DoodleContent;
import umonaz.omnibus.doodle.domain.model.vo.Path;

@Getter
@Builder
@RequiredArgsConstructor
public final class DoodleContentResponse {

    /**선을 구성하는 좌표(dx, dy) 객체의 배열 */
    private final List<PathResponse> path;

    /** 선의 HEX 색상 코드 (예: "#FF7AA9") */
    private final String color;

    /** 선의 굵기 */
    private final Double width;

    public static DoodleContentResponse of(final DoodleContent doodleContent){
        return DoodleContentResponse.builder()
                             .path(
                                doodleContent.getPath()
                                             .stream()
                                             .map( PathResponse::of )
                                             .toList()
                                )
                             .color(doodleContent.getColor())
                             .width(doodleContent.getWidth())
                             .build();
    }

    public static List<DoodleContentResponse> of(final List<DoodleContent> doodleContents){
        return doodleContents.stream()
                             .map(DoodleContentResponse::of)
                             .toList();
    }
}

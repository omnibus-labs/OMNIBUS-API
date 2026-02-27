package umonaz.omnibus.doodle.domain.model.vo;

import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Builder
public class DoodleContent {

    @Builder.Default
    private List<Path> path = new ArrayList<>();

    private String color;

    private Double width;
}

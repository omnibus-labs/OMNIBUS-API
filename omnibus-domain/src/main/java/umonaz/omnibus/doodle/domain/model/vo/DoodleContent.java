package umonaz.omnibus.doodle.domain.model.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Builder
public class DoodleContent implements Serializable{

    @Builder.Default
    private List<Map<String,Double>> path = new ArrayList<>();

    private String color;

    private Double width;
}

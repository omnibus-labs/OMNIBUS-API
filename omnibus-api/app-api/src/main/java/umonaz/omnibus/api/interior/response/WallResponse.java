package umonaz.omnibus.api.interior.response;

import java.util.Map;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.api.interior.response.nested.GradientResponse;
import umonaz.omnibus.interior.rdb.entity.Wall;

@Getter
@SuperBuilder(toBuilder = true)
public final class WallResponse extends InteriorResponse{

    private final Double aspectRatio;

    @JsonProperty("gradient")
    private final GradientResponse gradientResponse;

    private final Map<String, Double> uiProperties;

    public static WallResponse of(final Wall wall){
        return WallResponse.builder()
                            //common
                            .id(wall.getId().toString())
                            .name(wall.getName())
                            .imageUrl(Objects.isNull(wall.getImage())? null: wall.getImage().getFullURI())
                            .isPaid(wall.getIsPaid())
                            .price(wall.getPrice())
                            //common
                            .aspectRatio(wall.getAspectRatio())
                            .gradientResponse(GradientResponse.of(wall.getGradient()))
                            .uiProperties(wall.getUiProperties())
                            .build();
    }
}

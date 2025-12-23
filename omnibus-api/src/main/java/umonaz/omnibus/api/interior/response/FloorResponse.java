package umonaz.omnibus.api.interior.response;

import java.util.Map;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.interior.rdb.core.constant.FloorType;
import umonaz.omnibus.interior.rdb.entity.Floor;

@Getter
@SuperBuilder(toBuilder = true)
public final class FloorResponse extends InteriorResponse{

    @JsonProperty("type")
    private FloorType floorType;

    private Map<String, Object> pattern;

    private Double aspectRatio;

    public static FloorResponse of(final Floor floor){
        return FloorResponse.builder()
                            //common
                            .id(floor.getId().toString())
                            .name(floor.getName())
                            .imageUrl(Objects.isNull(floor.getImage())? null: floor.getImage().getFullURI())
                            .isPaid(floor.getIsPaid())
                            .price(floor.getPrice())
                            //common
                            .aspectRatio(floor.getAspectRatio())
                            .floorType(floor.getFloorType())
                            .pattern(floor.getPattern())
                            .build();
    }
}

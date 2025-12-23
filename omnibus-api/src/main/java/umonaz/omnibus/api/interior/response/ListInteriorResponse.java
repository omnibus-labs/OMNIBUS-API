package umonaz.omnibus.api.interior.response;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.interior.rdb.entity.Interior;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.rdb.entity.Wall;

@Getter
@RequiredArgsConstructor
@Builder
public final class ListInteriorResponse {

    @JsonProperty("walls")
    @Builder.Default
    private final List<WallResponse> wallResponses = new ArrayList<WallResponse>();

    @JsonProperty("floors")
    @Builder.Default
    private final List<FloorResponse> floorResponses = new ArrayList<FloorResponse>();

    @JsonProperty("props")
    @Builder.Default
    private final List<PropResponse> propResponses = new ArrayList<PropResponse>();

    public static ListInteriorResponse initalize(){
        return ListInteriorResponse.builder().build();
    }

    public static ListInteriorResponse of(final List<Interior> interiors){
        ListInteriorResponse listInterior = ListInteriorResponse.initalize();

        interiors.forEach(interior -> {
            switch( interior ) {
                case Wall wall -> listInterior.getWallResponses().add(WallResponse.of(wall));
                case Floor floor -> listInterior.getFloorResponses().add(FloorResponse.of(floor));
                case Prop prop -> listInterior.getPropResponses().add(PropResponse.of(prop));
                default -> {}
            }
        });

        return listInterior;
    }
}

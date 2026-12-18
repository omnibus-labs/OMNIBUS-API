package umonaz.omnibus.place.port.out;

import java.util.List;
import java.util.Optional;
import umonaz.omnibus.place.projection.PlaceView;

public interface PlaceSearchCache {

    Optional<List<PlaceView>> find(String query);

    void put(String query, List<PlaceView> places);
}

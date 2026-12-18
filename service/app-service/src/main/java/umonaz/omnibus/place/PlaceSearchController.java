package umonaz.omnibus.place;

import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.place.dto.PlaceResponse;
import umonaz.omnibus.place.facade.PlaceSearchFacade;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping(value = "/api/places/search")
public class PlaceSearchController implements PlaceSearchControllerSwagger {

    private final PlaceSearchFacade placeSearchFacade;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<List<PlaceResponse>> requestSearchPlaces(
            @RequestParam(value = "query") @Size(max = 80, message = "검색어는 80자 이하여야 합니다.") String query,
            @LoginToken UUID loginUserId) {
        return ApiEntity.ok(placeSearchFacade.search(loginUserId, query).stream()
                .map(PlaceResponse::of)
                .toList());
    }
}

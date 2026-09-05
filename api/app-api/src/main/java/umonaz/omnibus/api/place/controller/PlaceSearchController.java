package umonaz.omnibus.api.place.controller;

import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.place.response.PlaceResponse;
import umonaz.omnibus.api.place.swagger.PlaceSearchControllerSwagger;
import umonaz.omnibus.place.facade.PlaceSearchFacade;
import umonaz.omnibus.response.ApiEntity;

/**
 * 빈소 위치 검색.
 *
 * <p>앱이 카카오 로컬 API 를 직접 부르지 않게 하려고 둔 창구다. 로그인 없이는 부를 수 없다 —
 * {@code SecurityConfig} 의 {@code anyRequest().authenticated()} 가 이 경로도 덮는다. 프록시가 열려 있으면 서버의 카카오
 * 할당량이 곧 아무나 쓸 수 있는 공짜 지도 API 가 된다.
 */
@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping(value = "/api/places/search")
public class PlaceSearchController implements PlaceSearchControllerSwagger {

    private final PlaceSearchFacade placeSearchFacade;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<List<PlaceResponse>> requestSearchPlaces(
            @RequestParam(value = "query") @Size(max = 80, message = "검색어는 80자 이하여야 합니다.") String query) {
        return ApiEntity.ok(
                placeSearchFacade.search(query).stream().map(PlaceResponse::of).toList());
    }
}

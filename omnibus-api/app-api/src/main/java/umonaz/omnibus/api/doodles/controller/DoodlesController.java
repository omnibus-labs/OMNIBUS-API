package umonaz.omnibus.api.doodles.controller;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.doodles.request.DoodlesRequest;
import umonaz.omnibus.api.doodles.response.DoodlesResponse;
import umonaz.omnibus.api.doodles.swagger.DoodlesControllerSwagger;
import umonaz.omnibus.doodle.service.DoodleService;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@RestController
@RequestMapping(value = "/api/doodles")
@RequiredArgsConstructor
public class DoodlesController implements DoodlesControllerSwagger {

    private final DoodleService doodleService;

    @Override
    @RequestMapping(value = "/{userId}", method = RequestMethod.POST)
    public ApiEntity<DoodlesResponse> requestCreateDoodles(
            @PathVariable(value = "userId") @ValidUUID String id,
            @RequestBody DoodlesRequest doodlesRequest,
            @LoginToken UUID loginUserId) {
        return ApiEntity.ok(
                DoodlesResponse.of(doodleService.createDoodle(loginUserId.toString(), id, doodlesRequest.toCommand())));
    }
}

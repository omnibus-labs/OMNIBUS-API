package umonaz.omnibus.ad;

import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.ad.domain.command.DoorAdDeleteCommand;
import umonaz.omnibus.ad.dto.DoorAdDeleteRequest;
import umonaz.omnibus.ad.dto.DoorAdDeleteResponse;
import umonaz.omnibus.ad.facade.DoorAdFacade;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping(value = "/api/door/ads")
public class DoorAdController implements DoorAdControllerSwagger {

    private final DoorAdFacade doorAdFacade;

    @Override
    @RequestMapping(value = "/{adId}", method = RequestMethod.DELETE)
    public ApiEntity<DoorAdDeleteResponse> requestDeleteDoorAd(
            @PathVariable(value = "adId") @ValidUUID String adId,
            @RequestBody(required = false) DoorAdDeleteRequest doorAdDeleteRequest,
            @LoginToken UUID loginUserId) {

        DoorAdDeleteCommand command =
                Objects.isNull(doorAdDeleteRequest) ? DoorAdDeleteCommand.empty() : doorAdDeleteRequest.toCommand();

        return ApiEntity.ok(
                DoorAdDeleteResponse.of(doorAdFacade.deleteAd(UUID.fromString(adId), loginUserId, command)));
    }
}

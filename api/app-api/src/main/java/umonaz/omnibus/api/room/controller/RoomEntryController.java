package umonaz.omnibus.api.room.controller;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.room.response.RoomEntryResponse;
import umonaz.omnibus.api.room.swagger.RoomEntryControllerSwagger;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.room.facade.RoomFacade;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping(value = "/api/rooms")
public class RoomEntryController implements RoomEntryControllerSwagger {

    private final RoomFacade roomFacade;

    @Override
    @RequestMapping(value = "/{targetUserId}/entry-eligibility", method = RequestMethod.GET)
    public ApiEntity<RoomEntryResponse> requestCheckRoomEntry(
            @PathVariable(value = "targetUserId") @ValidUUID String targetUserId, @LoginToken UUID viewerUserId) {
        return ApiEntity.ok(RoomEntryResponse.of(roomFacade.checkEntry(UUID.fromString(targetUserId), viewerUserId)));
    }
}

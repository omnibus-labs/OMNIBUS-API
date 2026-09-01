package umonaz.omnibus.api.room.controller;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.room.request.RoomRequest;
import umonaz.omnibus.api.room.response.RoomResponse;
import umonaz.omnibus.api.room.swagger.MyRoomControllerSwagger;
import umonaz.omnibus.common.CrudGroup.Patch;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.room.facade.RoomFacade;
import umonaz.omnibus.support.LoginToken;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/myRoom")
public class MyRoomController implements MyRoomControllerSwagger {

    private final RoomFacade roomFacade;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<RoomResponse> requestFindMyRoom(@LoginToken UUID loginUserId) {
        return ApiEntity.ok(
                RoomResponse.of(roomFacade.findMyRoomOrDefault(loginUserId), roomFacade.countVisits(loginUserId)));
    }

    @Override
    @RequestMapping(method = RequestMethod.PATCH)
    public ApiEntity<RoomResponse> requestPatchMyRoom(
            @Validated(Patch.class) @RequestBody RoomRequest roomRequest, @LoginToken UUID loginUserId) {
        return ApiEntity.ok(RoomResponse.of(
                roomFacade.patchRoom(roomRequest.toCommand(), loginUserId), roomFacade.countVisits(loginUserId)));
    }
}

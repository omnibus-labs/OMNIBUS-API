package umonaz.omnibus.room.controller;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.door.controller.MyDoorController;
import umonaz.omnibus.global.response.ApiEntity;
import umonaz.omnibus.room.facade.RoomFacade;
import umonaz.omnibus.room.request.RoomRequest;
import umonaz.omnibus.room.response.RoomResponse;
import umonaz.omnibus.room.swagger.MyRoomControllerSwagger;
import org.springframework.web.bind.annotation.RequestMethod;
import static umonaz.omnibus.global.group.CrudGroup.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/myRoom")
public class MyRoomController implements MyRoomControllerSwagger {

    private final RoomFacade roomFacade;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<RoomResponse> requestFindMyRoom() {
        return ApiEntity.ok(RoomResponse.of(roomFacade.findMyRoomOrDefault(MyDoorController.TEST_USER_ID)));
    }

    @Override
    @RequestMapping(method = RequestMethod.PATCH)
    public ApiEntity<RoomResponse> requestPatchMyRoom( @Validated(Patch.class) @RequestBody RoomRequest roomRequest) {
        return ApiEntity.ok(RoomResponse.of(roomFacade.patchRoom(roomRequest.toCommand() ,MyDoorController.TEST_USER_ID)));
    }
    
}

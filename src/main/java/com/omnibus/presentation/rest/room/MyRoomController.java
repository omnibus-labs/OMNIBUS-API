package com.omnibus.presentation.rest.room;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.omnibus.application.room.facade.RoomFacade;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.infrastructure.common.CrudGroup.Patch;
import com.omnibus.presentation.rest.door.MyDoorController;
import com.omnibus.presentation.rest.room.dto.request.RoomRequest;
import com.omnibus.presentation.rest.room.dto.response.RoomResponse;
import com.omnibus.presentation.rest.room.swagger.MyRoomControllerSwagger;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMethod;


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
        return ApiEntity.ok(RoomResponse.of(roomFacade.patchRoom(roomRequest ,MyDoorController.TEST_USER_ID)));
    }
    
}

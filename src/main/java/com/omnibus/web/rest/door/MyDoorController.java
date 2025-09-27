package com.omnibus.web.rest.door;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.application.door.facade.DoorFacade;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.domain.door.Door;
import com.omnibus.web.rest.door.dto.response.MyDoorResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/mydoor")
public class MyDoorController {

    private final DoorFacade doorFacade;

    //현재 사용자(프로토타입 개발에서만 사용)
    private static final String TEST_USER_ID;

    static{
            TEST_USER_ID = new String("4c206fe1-af3f-4905-9ffa-d69d3f988a60");
    }

    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<MyDoorResponse> requestFindMyDoor(){
        Door door = doorFacade.findMyDoorOrDefault(TEST_USER_ID.trim());
        return ApiEntity.ok(MyDoorResponse.of(door, doorFacade.retrievedCurrentSigns(door)));
    }

}

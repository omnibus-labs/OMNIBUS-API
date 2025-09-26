package com.omnibus.web.rest.door;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.application.door.facade.DoorFacade;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.domain.door.Door;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/mydoor")
public class MyDoorController {

    private final DoorFacade doorFacade;

    //현재 사용자(프로토타입 개발에서만 사용)
    private static final String TEST_USER_ID;

    static{
            TEST_USER_ID = new String("004ac01c-3fbd-4200-9e7b-06c42600e248");
    }

    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<Door> requestFindMyDoor(){
        return ApiEntity.ok(doorFacade.findMyDoorOrDefault(TEST_USER_ID.trim()));
    }

}

package com.omnibus.presentation.rest.door;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.application.door.facade.DoorFacade;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.domain.door.Door;
import com.omnibus.infrastructure.annotation.VDUD;
import com.omnibus.infrastructure.common.CrudGroup.Patch;
import com.omnibus.presentation.rest.door.dto.request.DoorRequest;
import com.omnibus.presentation.rest.door.dto.response.DoorResponse;
import com.omnibus.presentation.rest.door.swagger.MyDoorControllerSwagger;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/mydoor")
public class MyDoorController implements MyDoorControllerSwagger {

    private final DoorFacade doorFacade;

    //현재 사용자(프로토타입 개발에서만 사용)
    public static String TEST_USER_ID= new String("63cdbea6-67dc-49b4-8824-4a407191c60a");

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<DoorResponse> requestFindMyDoor(){
        Door door = doorFacade.findMyDoorOrDefault(TEST_USER_ID.trim());
        return ApiEntity.ok(DoorResponse.ofMy(door));
    }

    @Override
    @RequestMapping(value = "/change-user",method = RequestMethod.GET)
    public ApiEntity<String> requestChangeUser(@RequestParam(value = "userId") @VDUD String userId){
        this.TEST_USER_ID = userId.trim();
        return ApiEntity.ok("변경이 완료되었습니다.");
    }

    @Override
    @RequestMapping(method = RequestMethod.PATCH)
    public ApiEntity<DoorResponse> requestPatchMyDoor(@Validated(Patch.class) @RequestBody DoorRequest doorRequest){
        Door door = doorFacade.patchMyDoor(doorRequest, TEST_USER_ID);
        return ApiEntity.ok(DoorResponse.ofMy(door));
    }


}

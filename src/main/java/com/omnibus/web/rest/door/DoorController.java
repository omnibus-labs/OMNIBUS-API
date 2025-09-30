package com.omnibus.web.rest.door;

import java.util.List;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.application.door.facade.DoorFacade;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.domain.door.Door;
import com.omnibus.infra.annotation.VDUD;


import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/doors")
public class DoorController {

    private final DoorFacade doorFacade;


    @RequestMapping(value = "/{id}",method = RequestMethod.GET)
    public ApiEntity<Door> requestFindDoor(@PathVariable(value = "id") @VDUD String doorId){
        return ApiEntity.ok(doorFacade.findDoor(doorId));
    }

    @RequestMapping(value = "/by-user/{id}",method = RequestMethod.GET)
    public ApiEntity<Door> requestFindDoorForUser(@PathVariable(value = "id") @VDUD String userId){
        return ApiEntity.ok(doorFacade.findDoor(userId));
    }

}

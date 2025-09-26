package com.omnibus.web.rest.door;

import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.application.door.facade.DoorFacade;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.domain.door.Door;

import static com.omnibus.infra.validator.CrudGroup.*;
import com.omnibus.web.rest.door.dto.request.DoorRequest;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/doors")
public class DoorController {

    private final DoorFacade doorFacade;

    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<List<Door>> requestFindAllDoors(){
        return ApiEntity.ok(doorFacade.findDoors());
    }

    @RequestMapping(value = "/{id}",method = RequestMethod.GET)
    public ApiEntity<Door> requestFindDoor(@PathVariable(value = "id") String doorId){
        return ApiEntity.ok(doorFacade.findDoor(doorId));
    }

    @RequestMapping(value = "/by-user/{id}",method = RequestMethod.GET)
    public ApiEntity<Door> requestFindDoorForUser(@PathVariable(value = "id") String userId){
        return ApiEntity.ok(doorFacade.findDoor(userId));
    }

    @RequestMapping(method = RequestMethod.POST)
    public ApiEntity<Door> requestCreateDoor(@Validated(Create.class) @RequestBody DoorRequest doorRequest){
        return ApiEntity.ok(doorFacade.createDoor(doorRequest));
    }
}

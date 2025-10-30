package com.omnibus.presentation.rest.door;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import com.omnibus.application.door.facade.DoorFacade;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.infrastructure.annotation.VDUD;
import com.omnibus.presentation.rest.door.constant.DoorSortBy;
import com.omnibus.presentation.rest.door.dto.DoorPage;
import com.omnibus.presentation.rest.door.dto.response.DoorResponse;
import com.omnibus.presentation.rest.door.dto.response.PageDoorResponse;
import com.omnibus.presentation.rest.door.swagger.DoorControllerSwagger;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/doors")
public class DoorController implements DoorControllerSwagger{

    private final DoorFacade doorFacade;

    @Override
    @RequestMapping(value = "/{id}",method = RequestMethod.GET)
    public ApiEntity<DoorResponse> requestFindDoor(@PathVariable(value = "id") @VDUD String doorId){
        return ApiEntity.ok(DoorResponse.of(doorFacade.findDoor(doorId)));
    }

    @Override
    @RequestMapping(value = "/by-user/{id}",method = RequestMethod.GET)
    public ApiEntity<DoorResponse> requestFindDoorForUser(@PathVariable(value = "id") @VDUD String userId){
        return ApiEntity.ok(DoorResponse.of(doorFacade.findDoorForUser(userId)));
    }

    @Override
    @RequestMapping(value = "/universe", method=RequestMethod.GET)
    public ApiEntity<PageDoorResponse> requestFindDoors(
        @RequestParam(name = "page", required = true) Integer page,
        @RequestParam(name = "pageSize", required = true) Integer size,
        @RequestParam(name = "sortBy", required = true) DoorSortBy sort
    ) {
        DoorPage doorPage = DoorPage.of(page, size, sort);
        return ApiEntity.ok(PageDoorResponse.of(doorFacade.findDoors(doorPage)));
    }
    
    
}

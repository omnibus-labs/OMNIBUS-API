package com.omnibus.web.rest.door;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.application.door.facade.DoorFacade;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.domain.door.Door;
import com.omnibus.infra.annotation.VDUD;
import com.omnibus.web.rest.door.constant.DoorSortBy;
import com.omnibus.web.rest.door.dto.DoorPage;
import com.omnibus.web.rest.door.dto.response.DoorResponse;
import com.omnibus.web.rest.door.dto.response.PageDoorResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/doors")
public class DoorController {

    private final DoorFacade doorFacade;

    @RequestMapping(value = "/{id}",method = RequestMethod.GET)
    public ApiEntity<DoorResponse> requestFindDoor(@PathVariable(value = "id") @VDUD String doorId){
        return ApiEntity.ok(DoorResponse.of(doorFacade.findDoor(doorId)));
    }

    @RequestMapping(value = "/by-user/{id}",method = RequestMethod.GET)
    public ApiEntity<DoorResponse> requestFindDoorForUser(@PathVariable(value = "id") @VDUD String userId){
        return ApiEntity.ok(DoorResponse.of(doorFacade.findDoor(userId)));
    }

    @RequestMapping(value = "/universe", method=RequestMethod.GET)
    public ApiEntity<PageDoorResponse> requestFindDoors(
        @RequestParam(name = "page", required = true) String page,
        @RequestParam(name = "pageSize", required = true) String size,
        @RequestParam(name = "sortBy", required = true) DoorSortBy sort
    ) {
        DoorPage doorPage = DoorPage.of(Integer.parseInt(page), Integer.parseInt(size), sort);
        return ApiEntity.ok(PageDoorResponse.of(doorFacade.findDoors(doorPage)));
    }
    
    
}

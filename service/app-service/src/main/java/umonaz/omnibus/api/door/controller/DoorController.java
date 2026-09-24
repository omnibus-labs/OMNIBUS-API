package umonaz.omnibus.api.door.controller;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.ad.facade.DoorAdFacade;
import umonaz.omnibus.api.door.response.door.DoorResponse;
import umonaz.omnibus.api.door.response.door.PageDoorResponse;
import umonaz.omnibus.api.door.swagger.DoorControllerSwagger;
import umonaz.omnibus.door.domain.command.PageCommand;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.domain.model.constant.DoorSortBy;
import umonaz.omnibus.door.facade.DoorFacade;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/door")
public class DoorController implements DoorControllerSwagger {

    private final DoorFacade doorFacade;

    private final DoorAdFacade doorAdFacade;

    @Override
    @RequestMapping(value = "/{doorId}", method = RequestMethod.GET)
    public ApiEntity<DoorResponse> requestFindDoor(
            @PathVariable(value = "doorId") @ValidUUID String doorId, @LoginToken UUID loginUserId) {
        Door door = doorFacade.findDoor(doorId);
        return ApiEntity.ok(DoorResponse.of(
                door,
                doorAdFacade.findActiveAds(door.getId()),
                doorFacade.isInyeonWith(loginUserId, door.getUser().getId())));
    }

    @Override
    @RequestMapping(value = "/by-user/{id}", method = RequestMethod.GET)
    public ApiEntity<DoorResponse> requestFindDoorForUser(
            @PathVariable(value = "id") @ValidUUID String userId, @LoginToken UUID loginUserId) {
        Door door = doorFacade.findDoorForUser(userId);
        return ApiEntity.ok(DoorResponse.of(
                door,
                doorAdFacade.findActiveAds(door.getId()),
                doorFacade.isInyeonWith(loginUserId, door.getUser().getId())));
    }

    @Override
    @RequestMapping(value = "/universe", method = RequestMethod.GET)
    public ApiEntity<PageDoorResponse> requestFindDoors(
            @RequestParam(name = "page", required = true) Integer page,
            @RequestParam(name = "pageSize", required = true) Integer size,
            @RequestParam(name = "sortBy", required = true) DoorSortBy sort,
            @LoginToken UUID loginUserId) {
        PageCommand doorPage = PageCommand.of(page, size, sort);
        Page<Door> doors = doorFacade.findDoors(doorPage);
        return ApiEntity.ok(PageDoorResponse.of(doors, doorFacade.findInyeonOwnerIds(loginUserId, doors)));
    }
}

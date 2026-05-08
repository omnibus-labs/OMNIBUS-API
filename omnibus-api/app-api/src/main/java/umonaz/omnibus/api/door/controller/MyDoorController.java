package umonaz.omnibus.api.door.controller;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.door.request.door.DoorRequest;
import umonaz.omnibus.api.door.response.door.DoorResponse;
import umonaz.omnibus.api.door.swagger.MyDoorControllerSwagger;
import umonaz.omnibus.common.CrudGroup.Patch;
import umonaz.omnibus.common.OmnibusTestUser;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.facade.DoorFacade;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.validator.ValidUUID;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/mydoor")
public class MyDoorController implements MyDoorControllerSwagger {

    private final DoorFacade doorFacade;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<DoorResponse> requestFindMyDoor() {
        Door door = doorFacade.findMyDoorOrDefault(OmnibusTestUser.USER_ID.toString());
        return ApiEntity.ok(DoorResponse.ofMy(door));
    }

    @Override
    @RequestMapping(value = "/change-user", method = RequestMethod.GET)
    public ApiEntity<String> requestChangeUser(@RequestParam(value = "userId") @ValidUUID String userId) {
        OmnibusTestUser.USER_ID = UUID.fromString(userId);
        return ApiEntity.ok("변경이 완료되었습니다.");
    }

    @Override
    @RequestMapping(method = RequestMethod.PATCH)
    public ApiEntity<DoorResponse> requestPatchMyDoor(@Validated(Patch.class) @RequestBody DoorRequest doorRequest) {
        Door door = doorFacade.patchMyDoor(doorRequest.toCommand(), OmnibusTestUser.USER_ID.toString());
        return ApiEntity.ok(DoorResponse.ofMy(door));
    }
}

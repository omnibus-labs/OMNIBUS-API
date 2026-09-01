package umonaz.omnibus.api.door.controller;

import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import umonaz.omnibus.ad.facade.DoorAdFacade;
import umonaz.omnibus.api.doodles.response.DoodleImageResponse;
import umonaz.omnibus.api.door.request.door.DoorRequest;
import umonaz.omnibus.api.door.request.door.EraserUseRequest;
import umonaz.omnibus.api.door.response.door.DoorResponse;
import umonaz.omnibus.api.door.response.door.EraserUseResponse;
import umonaz.omnibus.api.door.swagger.MyDoorControllerSwagger;
import umonaz.omnibus.common.CrudGroup.Patch;
import umonaz.omnibus.doodle.service.DoodleService;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.facade.DoorFacade;
import umonaz.omnibus.file.MultipartImageFile;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping(value = "/api/mydoor")
public class MyDoorController implements MyDoorControllerSwagger {

    private final DoorFacade doorFacade;

    private final DoorAdFacade doorAdFacade;

    private final DoodleService doodleService;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<DoorResponse> requestFindMyDoor(@LoginToken UUID loginUserId) {
        Door door = doorFacade.findMyDoorOrDefault(loginUserId.toString());
        return ApiEntity.ok(DoorResponse.ofMy(door, doorAdFacade.findActiveAds(door.getId())));
    }

    @Override
    @RequestMapping(method = RequestMethod.PATCH)
    public ApiEntity<DoorResponse> requestPatchMyDoor(
            @Validated(Patch.class) @RequestBody DoorRequest doorRequest, @LoginToken UUID loginUserId) {
        Door door = doorFacade.patchMyDoor(doorRequest.toCommand(), loginUserId.toString());
        return ApiEntity.ok(DoorResponse.ofMy(door, doorAdFacade.findActiveAds(door.getId())));
    }

    @Override
    @RequestMapping(value = "/eraser/use", method = RequestMethod.POST)
    public ApiEntity<EraserUseResponse> requestUseEraser(
            @Valid @RequestBody EraserUseRequest eraserUseRequest, @LoginToken UUID loginUserId) {
        return ApiEntity.ok(
                EraserUseResponse.of(doorFacade.useEraser(loginUserId.toString(), eraserUseRequest.source())));
    }

    @Override
    @RequestMapping(value = "/doodles", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiEntity<DoodleImageResponse> requestSaveMyDoodleImage(
            @RequestPart("doodleImage") MultipartFile doodleImage, @LoginToken UUID loginUserId) {
        return ApiEntity.ok(DoodleImageResponse.of(
                doodleService.saveMyDoodleImage(loginUserId.toString(), MultipartImageFile.of(doodleImage))));
    }

    @Override
    @RequestMapping(value = "/doodles", method = RequestMethod.DELETE)
    public ApiEntity<DoodleImageResponse> requestDeleteMyDoodleImage(@LoginToken UUID loginUserId) {
        doodleService.deleteMyDoodleImage(loginUserId.toString());
        return ApiEntity.ok(DoodleImageResponse.empty());
    }
}

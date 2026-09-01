package umonaz.omnibus.api.doodles.controller;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import umonaz.omnibus.api.doodles.response.DoodleImageResponse;
import umonaz.omnibus.api.doodles.swagger.DoodlesControllerSwagger;
import umonaz.omnibus.doodle.service.DoodleService;
import umonaz.omnibus.file.MultipartImageFile;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@RestController
@Validated
@RequestMapping(value = "/api/doodles")
@RequiredArgsConstructor
public class DoodlesController implements DoodlesControllerSwagger {

    private final DoodleService doodleService;

    @Override
    @RequestMapping(value = "/{doorId}", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiEntity<DoodleImageResponse> requestSaveDoodleImage(
            @PathVariable(value = "doorId") @ValidUUID String doorId,
            @RequestPart("doodleImage") MultipartFile doodleImage,
            @LoginToken UUID loginUserId) {
        return ApiEntity.ok(DoodleImageResponse.of(doodleService.saveDoodleImage(
                UUID.fromString(doorId), loginUserId, MultipartImageFile.of(doodleImage))));
    }
}

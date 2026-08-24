package umonaz.omnibus.api.decoration;

import static umonaz.omnibus.common.CrudGroup.*;

import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.api.door.request.decoration.DoorDecorationPatchRequest;
import umonaz.omnibus.api.door.request.decoration.DoorDecorationRequest;
import umonaz.omnibus.api.door.response.decoration.ListDoorDecorationResponse;
import umonaz.omnibus.api.door.response.decoration.nested.DoorDecorationResponse;
import umonaz.omnibus.api.door.swagger.DoorDecorationControllerSwagger;
import umonaz.omnibus.decoration.service.DoorDecorationService;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.validator.ValidUUID;

/**
 * 문 관련 API 컨트롤러
 * 문 상세 정보 조회 등을 담당
 */
@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/api/doors/decoration")
public class DoorDecorationController implements DoorDecorationControllerSwagger {

    private final DoorDecorationService decorationService;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<ListDoorDecorationResponse> requestFindAllDoorDecorations() {
        return ApiEntity.ok(ListDoorDecorationResponse.of(decorationService.findDoorDecorations().stream()
                .map(DoorDecorationResponse::of)
                .toList()));
    }

    @Override
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ApiEntity<DoorDecorationResponse> requestFindDoorDecoration(
            @PathVariable(value = "id") @ValidUUID String id) {
        return ApiEntity.ok(DoorDecorationResponse.of(decorationService.findDoorDecoration(id)));
    }

    @Override
    @RequestMapping(method = RequestMethod.POST)
    public ApiEntity<DoorDecorationResponse> requestCreateDoorDecoration(
            @Validated(Create.class) @RequestBody DoorDecorationRequest decorationRequest) {
        return ApiEntity.ok(
                DoorDecorationResponse.of(decorationService.createDoorDecoration(decorationRequest.toCommand())));
    }

    @Override
    @RequestMapping(value = "/{id}", method = RequestMethod.PATCH)
    public ApiEntity<DoorDecorationResponse> requestPatchDoorDecoration(
            @PathVariable(value = "id") @ValidUUID String id,
            @RequestBody @Validated(Patch.class) DoorDecorationPatchRequest decorationRequest) {
        return ApiEntity.ok(
                DoorDecorationResponse.of(decorationService.patchDoorDecoration(id, decorationRequest.toCommand())));
    }

    @Override
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public ApiEntity<String> requestDeleteDoorDecoration(@PathVariable(value = "id") @ValidUUID String id) {
        decorationService.deleteDoorDecoration(id);
        return ApiEntity.ok("해당 엔티티를 삭제했습니다");
    }
}

package com.omnibus.web.rest.door;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.application.door.DoorDecorationService;
import com.omnibus.application.door.facade.DoorDecorationFacade;
import com.omnibus.core.dto.ApiEntity;

import static com.omnibus.infra.validator.CrudGroup.*;

import java.util.List;

import com.omnibus.web.rest.door.dto.request.DoorDecorationPatchRequest;
import com.omnibus.web.rest.door.dto.request.DoorDecorationRequest;
import com.omnibus.web.rest.door.dto.response.nested.DoorDecorationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMethod;


/**
 * 문 관련 API 컨트롤러
 * 문 상세 정보 조회 등을 담당
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/door-decoration")
public class DoorDecorationController {

    private final DoorDecorationFacade doorDecorationService;

    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<List<DoorDecorationResponse>> requestFindAllDoorDecorations(){
        return ApiEntity.ok(
            doorDecorationService.findAllDoorDecorations().stream()
                                                          .map(DoorDecorationResponse::of)
                                                          .toList()
        );
    }   

    @RequestMapping(value = "/{id}",method = RequestMethod.GET)
    public ApiEntity<DoorDecorationResponse> requestFindDoorDecoration(@PathVariable(value = "id") String id){
        return ApiEntity.ok(DoorDecorationResponse.of(doorDecorationService.findDoorDecoration(id)));
    }

    @RequestMapping(method = RequestMethod.POST)
    public ApiEntity<DoorDecorationResponse> requestCreateDoorDecoration(@Validated(Create.class) @RequestBody DoorDecorationRequest decorationRequest) {
        return ApiEntity.ok(DoorDecorationResponse.of(doorDecorationService.createDoorDecoration(decorationRequest)));
    }

    @RequestMapping(value = "/{id}", method = RequestMethod.PATCH)
    public ApiEntity<DoorDecorationResponse> requestPatchDoorDecoration(@PathVariable(value = "id") String id, @RequestBody DoorDecorationPatchRequest decorationRequest ){
        return ApiEntity.ok(DoorDecorationResponse.of(doorDecorationService.patchDoorDecoration(id, decorationRequest)));
    }

    @RequestMapping(value = "/{id}",method = RequestMethod.DELETE)
    public ApiEntity<String> requestDeleteDoorDecoration(@PathVariable(value = "id") String id) {
        doorDecorationService.deleteDoorDecoration(id);
        return ApiEntity.ok("해당 엔티티를 삭제했습니다");
    }

    @RequestMapping(method = RequestMethod.DELETE)
    public ApiEntity<String> requestDeleteDoorDecorations() {
        doorDecorationService.deleteDoorDecorations();
        return ApiEntity.ok("모든 엔티티를 삭제했습니다");
    }
}
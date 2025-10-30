package com.omnibus.presentation.rest.door_decoration;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.application.door_decoration.facade.DoorDecorationFacade;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationPatchRequest;
import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationRequest;
import com.omnibus.presentation.rest.door_decoration.dto.response.ListDoorDecorationResponse;
import com.omnibus.presentation.rest.door_decoration.dto.response.nested.DoorDecorationResponse;
import com.omnibus.presentation.rest.door_decoration.swagger.DoorDecorationControllerSwagger;

import static com.omnibus.infrastructure.common.CrudGroup.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMethod;


/**
 * 문 관련 API 컨트롤러
 * 문 상세 정보 조회 등을 담당
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/doors/decoration")
public class DoorDecorationController implements DoorDecorationControllerSwagger{

    private final DoorDecorationFacade doorDecorationFacade;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<ListDoorDecorationResponse> requestFindAllDoorDecorations(){
        return ApiEntity.ok(
            ListDoorDecorationResponse.of(
                doorDecorationFacade.findAllDoorDecorations().stream()
                                                          .map(DoorDecorationResponse::of)
                                                          .toList()
            )
        );
    }   

    @Override
    @RequestMapping(value = "/{id}",method = RequestMethod.GET)
    public ApiEntity<DoorDecorationResponse> requestFindDoorDecoration(@PathVariable(value = "id") String id){
        return ApiEntity.ok(DoorDecorationResponse.of(doorDecorationFacade.findDoorDecoration(id)));
    }

    @Override
    @RequestMapping(method = RequestMethod.POST)
    public ApiEntity<DoorDecorationResponse> requestCreateDoorDecoration(@Validated(Create.class) @RequestBody DoorDecorationRequest decorationRequest) {
        return ApiEntity.ok(DoorDecorationResponse.of(doorDecorationFacade.createDoorDecoration(decorationRequest)));
    }

    @Override
    @RequestMapping(value = "/{id}", method = RequestMethod.PATCH)
    public ApiEntity<DoorDecorationResponse> requestPatchDoorDecoration(@PathVariable(value = "id") String id, @RequestBody DoorDecorationPatchRequest decorationRequest ){
        return ApiEntity.ok(DoorDecorationResponse.of(doorDecorationFacade.patchDoorDecoration(id, decorationRequest)));
    }

    @Override
    @RequestMapping(value = "/{id}",method = RequestMethod.DELETE)
    public ApiEntity<String> requestDeleteDoorDecoration(@PathVariable(value = "id") String id) {
        doorDecorationFacade.deleteDoorDecoration(id);
        return ApiEntity.ok("해당 엔티티를 삭제했습니다");
    }

    @Override
    @RequestMapping(method = RequestMethod.DELETE)
    public ApiEntity<String> requestDeleteDoorDecorations() {
        doorDecorationFacade.deleteDoorDecorations();
        return ApiEntity.ok("모든 엔티티를 삭제했습니다");
    }
}
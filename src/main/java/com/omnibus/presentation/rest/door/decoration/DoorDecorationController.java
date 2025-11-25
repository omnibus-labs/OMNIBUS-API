package com.omnibus.presentation.rest.door.decoration;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.presentation.rest.door.decoration.dto.request.DoorDecorationPatchRequest;
import com.omnibus.presentation.rest.door.decoration.dto.request.DoorDecorationRequest;
import com.omnibus.presentation.rest.door.decoration.dto.response.ListDoorDecorationResponse;
import com.omnibus.presentation.rest.door.decoration.dto.response.nested.DoorDecorationResponse;
import com.omnibus.presentation.rest.door.decoration.service.DoorDecorationService;
import com.omnibus.presentation.rest.door.decoration.swagger.DoorDecorationControllerSwagger;

import jakarta.validation.Valid;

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

    private final DoorDecorationService decorationService;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<ListDoorDecorationResponse> requestFindAllDoorDecorations(){
        return ApiEntity.ok(
            ListDoorDecorationResponse.of(
                decorationService.findDoorDecorations().stream()
                                                       .map(DoorDecorationResponse::of)
                                                       .toList()
            )
        );
    }   

    @Override
    @RequestMapping(value = "/{id}",method = RequestMethod.GET)
    public ApiEntity<DoorDecorationResponse> requestFindDoorDecoration(@PathVariable(value = "id") String id){
        return ApiEntity.ok(DoorDecorationResponse.of(decorationService.findDoorDecoration(id)));
    }

    @Override
    @RequestMapping(method = RequestMethod.POST)
    public ApiEntity<DoorDecorationResponse> requestCreateDoorDecoration(@Validated(Create.class) @RequestBody DoorDecorationRequest decorationRequest) {
        return ApiEntity.ok(DoorDecorationResponse.of(decorationService.createDoorDecoration(decorationRequest)));
    }

    @Override
    @RequestMapping(value = "/{id}", method = RequestMethod.PATCH)
    public ApiEntity<DoorDecorationResponse> requestPatchDoorDecoration(@PathVariable(value = "id") String id, @RequestBody @Valid DoorDecorationPatchRequest decorationRequest ){
        return ApiEntity.ok(DoorDecorationResponse.of(decorationService.patchDoorDecoration(id, decorationRequest)));
    }

    @Override
    @RequestMapping(value = "/{id}",method = RequestMethod.DELETE)
    public ApiEntity<String> requestDeleteDoorDecoration(@PathVariable(value = "id") String id) {
        decorationService.deleteDoorDecoration(id);
        return ApiEntity.ok("해당 엔티티를 삭제했습니다");
    }

}
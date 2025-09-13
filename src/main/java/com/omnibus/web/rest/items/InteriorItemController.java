package com.omnibus.web.rest.items;

import static com.omnibus.infra.validator.CrudGroup.*;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.application.items.InteriorItemService;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.web.rest.items.dto.InteriorItemRequest;
import com.omnibus.web.rest.items.dto.InteriorItemResponse;
import com.omnibus.web.rest.items.swagger.InteriorItemControllerSwagger;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/interior")
public class InteriorItemController implements InteriorItemControllerSwagger{

    private final InteriorItemService interiorItemService;

    @Override
    @RequestMapping(value = "/items",method = RequestMethod.GET)
    public ApiEntity<List<InteriorItemResponse>> requestFindInteriorItem(){
        return ApiEntity.ok(
            interiorItemService.findInteriorItems()
                               .stream()
                               .map(InteriorItemResponse::of)
                               .collect(Collectors.toList()));
    }

    @Override
    @RequestMapping(value = "/item/{id}",method = RequestMethod.GET)
    public ApiEntity<InteriorItemResponse> requestFindInteriorItem(@PathVariable(value = "id") String id){
        return ApiEntity.ok(InteriorItemResponse.of(interiorItemService.findInteriorItem(id)));
    }

    @Override
    @RequestMapping(value = "/item/create-dummy",method = RequestMethod.GET)
    public ApiEntity<InteriorItemResponse> requestCreateDummyInteriorItem(){
        return ApiEntity.ok(InteriorItemResponse.of(interiorItemService.createDummyInteriorItem()));
    }

    @Override
    @RequestMapping(value = "/item", method = RequestMethod.PUT)
    public ApiEntity<InteriorItemResponse> requestUpdateInteriorItem(@RequestBody @Validated(Update.class) InteriorItemRequest interiorItemRequest){
        return ApiEntity.ok(InteriorItemResponse.of(interiorItemService.updateInteriorItem(interiorItemRequest)));
    }

    @Override
    @RequestMapping(value = "/item/{id}", method = RequestMethod.PATCH)
    public ApiEntity<InteriorItemResponse> requestPatchInteriorItem(@PathVariable("id") String id ,@RequestBody @Validated(Patch.class) InteriorItemRequest interiorItemRequest){
        return ApiEntity.ok(InteriorItemResponse.of(interiorItemService.patchInteriorItem(id,interiorItemRequest)));
    }

    @Override
    @RequestMapping(value = "/item/{id}", method = RequestMethod.DELETE)
    public ApiEntity<String> requestDelteInteriorItem(@PathVariable("id") String id){
        interiorItemService.deleteInteriorItem(id);
        return ApiEntity.ok("삭제를 완료하였습니다.");
    }

    @Override
    @RequestMapping(value = "/item/reset", method = RequestMethod.DELETE)
    public ApiEntity<String> requestDelteAllInteriorItem(){
        interiorItemService.deleteInteriorItems();
        return ApiEntity.ok("전체 삭제를 완료하였습니다.");
    }

}

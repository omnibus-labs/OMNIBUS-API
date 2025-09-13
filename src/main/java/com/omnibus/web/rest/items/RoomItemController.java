package com.omnibus.web.rest.items;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.application.items.RoomItemService;
import com.omnibus.application.items.facade.ItemFacade;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.infra.validator.CrudGroup.Create;
import com.omnibus.infra.validator.CrudGroup.Patch;
import com.omnibus.infra.validator.CrudGroup.Update;
import com.omnibus.web.rest.items.dto.RoomItemRequest;
import com.omnibus.web.rest.items.dto.RoomItemResponse;
import com.omnibus.web.rest.items.swagger.RoomItemControllerSwagger;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/room")
public class RoomItemController implements RoomItemControllerSwagger{
    
    private final RoomItemService roomItemService;
    private final ItemFacade itemFacade;

    @Override
    @RequestMapping(value = "/items", method = RequestMethod.GET)
    public ApiEntity<List<RoomItemResponse>> requestFindRoomItems(){
        return ApiEntity.ok(
            roomItemService.findRoomItems()
                               .stream()
                               .map(RoomItemResponse::of)
                               .collect(Collectors.toList()));
    }

    @Override
    @RequestMapping(value = "/item/{id}",method = RequestMethod.GET)
    public ApiEntity<RoomItemResponse> requestFindRoomItem(@PathVariable(value = "id") String id){
        return ApiEntity.ok(RoomItemResponse.of(roomItemService.findRoomItem(id)));
    }

    @Override
    @RequestMapping(value = "/item/create-dummy/{id}",method = RequestMethod.GET)
    public ApiEntity<RoomItemResponse> requestCreateDummyRoomItem(@PathVariable(value = "id") String id){
        return ApiEntity.ok(RoomItemResponse.of(itemFacade.createDummyRoomItem(id)));
    }

    @Override
    @RequestMapping(value = "/item/{id}",method = RequestMethod.POST)
    public ApiEntity<RoomItemResponse> requestCreateRoomItem(@RequestBody @Validated(Create.class) RoomItemRequest roomItemRequest){
        return ApiEntity.ok(RoomItemResponse.of(itemFacade.createRoomItem(roomItemRequest)));
    }

    @Override
    @RequestMapping(value = "/item",method = RequestMethod.PUT)
    public ApiEntity<RoomItemResponse> requestUpdateRoomItem(@RequestBody @Validated(Update.class) RoomItemRequest roomItemRequest){
        return ApiEntity.ok(RoomItemResponse.of(roomItemService.updateRoomItem(roomItemRequest)));
    }

    @Override
    @RequestMapping(value = "/item/{id}", method = RequestMethod.PATCH)
    public ApiEntity<RoomItemResponse> requestPatchRoomItem(@PathVariable("id") String id ,@RequestBody @Validated(Patch.class) RoomItemRequest roomItemRequest){
        return ApiEntity.ok(RoomItemResponse.of(roomItemService.patchRoomItem(id,roomItemRequest)));
    }

    @Override
    @RequestMapping(value = "/item/{id}", method = RequestMethod.DELETE)
    public ApiEntity<String> requestDelteRoomItem(@PathVariable("id") String id){
        roomItemService.deleteInteriorItem(id);
        return ApiEntity.ok("삭제를 완료하였습니다.");
    }

    @Override
    @RequestMapping(value = "/item/reset", method = RequestMethod.DELETE)
    public ApiEntity<String> requestDelteAllRoomItems(){
        roomItemService.deleteInteriorItems();
        return ApiEntity.ok("전체 삭제를 완료하였습니다.");
    }

}

package com.omnibus.application.door_decoration.facade;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.application.assets.AssetsService;
import com.omnibus.application.door_decoration.DoorDecorationService;
import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.door_decoration.DoorDecoration;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.domain.door_decoration.Sign;
import com.omnibus.infrastructure.exception.InternalServerErrorException;
import com.omnibus.presentation.rest.door_decoration.dto.DecorationAssets;
import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationPatchRequest;
import com.omnibus.presentation.rest.door_decoration.dto.request.DoorDecorationRequest;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@Transactional
public class DoorDecorationFacade {

    private final DoorDecorationService doorDecorationService;

    private final AssetsService assetsService;

    public DoorDecoration findDoorDecoration(final String doorDecorationId){
        return doorDecorationService.findDoorDecoration(doorDecorationId);
    }
    
    public List<DoorDecoration> findAllDoorDecorations(){
        return doorDecorationService.findAllDoorDecorations();
    }

    public DoorDecoration patchDoorDecoration(final String doorDecorationId, DoorDecorationPatchRequest doorDecorationRequest){
        DoorDecoration findDecoration = doorDecorationService.findDoorDecoration(doorDecorationId);
        return doorDecorationService.patchDoorDecoration(assets(findDecoration, DecorationAssets.of(doorDecorationRequest)),doorDecorationRequest);
    }

    public DoorDecoration createDoorDecoration(DoorDecorationRequest doorDecorationRequest){
        return doorDecorationService.createDoorDecoration(assets(doorDecorationRequest.toEntity(),DecorationAssets.of(doorDecorationRequest)));
    }

    public DoorDecoration assets(DoorDecoration doorDecoration, DecorationAssets doorDecorationRequest){

        if(Objects.nonNull(doorDecorationRequest.getPreviewAssetsId())){
            Assets findasset = assetsService.findAssets(doorDecorationRequest.getPreviewAssetsId());
            //단방향
            doorDecoration.setImage(findasset);
        }

        if(Objects.nonNull(doorDecorationRequest.getVariants()) && !doorDecorationRequest.getVariants().isEmpty() && doorDecoration instanceof Handle handle){

            List<Assets> findAssets = assetsService.findAssets(doorDecorationRequest.getVariants().values().stream().collect(Collectors.toSet()));
            List<String> resultAssetsIds = findAssets.stream().map(asset -> asset.getId().toString()).collect(Collectors.toList());

            Map<String,Assets> variants = doorDecorationRequest.getVariants()
                                                               .entrySet()
                                                               .stream()
                                                               .filter(entry -> resultAssetsIds.contains(entry.getValue()))
                                                               .collect(Collectors.toMap(
                                                                entry -> entry.getKey(),
                                                                entry -> findAssets.stream()
                                                                                   .filter(asset -> asset.getId().toString().equals(entry.getValue()))
                                                                                   .findFirst()
                                                                                   .orElseThrow(() -> new InternalServerErrorException("전산 오류가 발생했어요."))));
            
            handle.getVariants().clear();
            handle.setVariants(variants);
        }
        else if(Objects.nonNull(doorDecorationRequest.getSignAssetsId()) && doorDecoration instanceof Sign sign){
            sign.setAsset(assetsService.findAssets(doorDecorationRequest.getSignAssetsId()));
        }

        return doorDecoration;
    }

    public void deleteDoorDecoration(final String id){
        doorDecorationService.deleteDoorDecoration(id);
    }

    public void deleteDoorDecorations(){
        doorDecorationService.deleteDoorDecorations();
    }

}

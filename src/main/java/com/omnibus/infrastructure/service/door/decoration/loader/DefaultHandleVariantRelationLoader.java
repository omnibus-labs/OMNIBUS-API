package com.omnibus.infrastructure.service.door.decoration.loader;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import com.omnibus.application.assets.usecase.GetAssetsUseCase;
import com.omnibus.application.door.loader.HandleVariantRelationLoader;
import com.omnibus.core.door_decoration.DoorDecorationProvider;
import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.door.decoration.Handle;
import com.omnibus.domain.door.decoration.variant.HandleVariant;
import com.omnibus.presentation.rest.door_decoration.dto.request.nested.VariantRequest;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DefaultHandleVariantRelationLoader implements HandleVariantRelationLoader{

    //service - usecase
    private final GetAssetsUseCase getAssetsUseCase;

    @Override
    public void apply(List<VariantRequest> variantRequests, Handle handle){
        List<Assets> images = getAssetsUseCase.execute(DoorDecorationProvider.convertToUuidList(variantRequests));

        Map<String, Assets> byId = images.stream()
                                         .collect(Collectors.toMap(image -> image.getId().toString(), Function.identity()));
        List<HandleVariant> variants = variantRequests.stream()
                                                      .map(variantRequest -> HandleVariant.builder()
                                                                                          .image(byId.get(variantRequest.imageId()))
                                                                                          .slot(variantRequest.slot())
                                                                                          .build()
                                                      ).toList();
        
        //연관관계 설정
        handle.setRelationShip(variants);  
    }
}

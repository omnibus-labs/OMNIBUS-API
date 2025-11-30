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
import com.omnibus.presentation.rest.door.decoration.dto.request.nested.VariantRequest;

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
        
        variantRequests.forEach(variantRequest -> HandleVariant.builder()
                                                           .slot(variantRequest.slot())
                                                           .build()
                                                           .assignImage(byId.get(variantRequest.imageId()))
                                                           .attachHandle(handle));
        
    }

    private List<UUID> convertToUuidList( final List<VariantRequest> variantRequests ){
        return variantRequests.stream()
                              .map(variantRequest -> UUID.fromString(variantRequest.imageId()))
                              .collect(Collectors.toList());
    } 
}

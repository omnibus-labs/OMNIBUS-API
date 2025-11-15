package com.omnibus.core.door_decoration;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.omnibus.presentation.rest.door.decoration.dto.request.nested.VariantRequest;

public class DoorDecorationProvider {

    public static List<UUID> convertToUuidList( final List<VariantRequest> variantRequests ){
        return variantRequests.stream()
                              .map(variantRequest -> UUID.fromString(variantRequest.imageId()))
                              .collect(Collectors.toList());
    } 
}

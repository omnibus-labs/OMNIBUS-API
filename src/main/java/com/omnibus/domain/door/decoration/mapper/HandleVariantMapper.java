package com.omnibus.domain.door.decoration.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.omnibus.domain.door.decoration.variant.HandleVariant;
import com.omnibus.presentation.rest.door.decoration.dto.request.nested.VariantRequest;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface HandleVariantMapper {

    @Mapping(target = "handleId", ignore = true)
    @Mapping(target = "imageId", ignore = true)
    @Mapping(target = "handle", ignore = true)
    @Mapping(target = "image", ignore = true)
    void patchMap(@MappingTarget HandleVariant handleVariant, VariantRequest variantRequest);
} 

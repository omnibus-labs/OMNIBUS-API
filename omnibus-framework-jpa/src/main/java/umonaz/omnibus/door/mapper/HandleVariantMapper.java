package umonaz.omnibus.door.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import umonaz.omnibus.door.rdb.entity.variant.HandleVariant;
import umonaz.omnibus.door.rdb.service.command.param.VariantParam;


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
    void patchMap(@MappingTarget HandleVariant handleVariant, VariantParam variantParam);
} 

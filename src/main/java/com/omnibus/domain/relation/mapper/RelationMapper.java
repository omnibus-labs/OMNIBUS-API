package com.omnibus.domain.relation.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.omnibus.domain.relation.Relation;
import com.omnibus.presentation.rest.relation.dto.request.RelationRequest;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface RelationMapper {

    @Mappings({
        @Mapping(target = "status", source = "status"),
        @Mapping(target = "relationName", source = "relationName")
    })
    void patchMap(@MappingTarget Relation relation, RelationRequest relationRequest);
} 

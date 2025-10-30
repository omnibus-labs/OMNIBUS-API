package com.omnibus.domain.secrets.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import com.omnibus.domain.secrets.Secrets;
import com.omnibus.presentation.rest.secrets.dto.SecretsRequest;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface SecretsMapper {

    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "assets", ignore = true)
    void patchMap(@MappingTarget Secrets secrets, SecretsRequest secretsRequest);

    com.omnibus.domain.secrets.vo.Position map(com.omnibus.presentation.rest.secrets.nested.Position position);

} 
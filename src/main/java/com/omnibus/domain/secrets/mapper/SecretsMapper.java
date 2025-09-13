package com.omnibus.domain.secrets.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import com.omnibus.domain.secrets.Secrets;
import com.omnibus.web.rest.secrets.dto.SecretsRequest;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface SecretsMapper {

    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "assets", ignore = true)
    void patchMap(@MappingTarget Secrets secrets, SecretsRequest secretsRequest);

    com.omnibus.domain.secrets.nested.Position map(com.omnibus.web.rest.secrets.nested.Position position);

} 
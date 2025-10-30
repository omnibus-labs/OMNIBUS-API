package com.omnibus.domain.advertisement.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.omnibus.presentation.rest.advertisement.dto.AdvertisementPositionUpdateRequest;
import com.omnibus.presentation.rest.advertisement.dto.AdvertisementPositionUpdateResponse;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface AdvertisementMapper {

    AdvertisementPositionUpdateResponse.Position toResponsePosition(
        AdvertisementPositionUpdateRequest.Position requestPosition);
    
    AdvertisementPositionUpdateRequest.Position toRequestPosition(
        AdvertisementPositionUpdateResponse.Position responsePosition);
}
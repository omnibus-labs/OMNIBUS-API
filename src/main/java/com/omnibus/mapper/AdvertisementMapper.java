package com.omnibus.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.omnibus.dto.advertisement.AdvertisementPositionUpdateRequest;
import com.omnibus.dto.advertisement.AdvertisementPositionUpdateResponse;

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
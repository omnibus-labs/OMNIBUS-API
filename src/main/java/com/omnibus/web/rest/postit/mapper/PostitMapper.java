package com.omnibus.web.rest.postit.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.omnibus.web.rest.postit.dto.PostitHiddenRangesUpdateResponse;
import com.omnibus.web.rest.postit.dto.PostitPositionUpdateResponse;
import com.omnibus.web.rest.postit.dto.PostitResponse;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface PostitMapper {

    PostitResponse.Position toResponsePosition(PostitPositionUpdateResponse.Position position);
    
    PostitPositionUpdateResponse.Position toPositionUpdateResponsePosition(PostitResponse.Position position);
    
    PostitResponse.HiddenRange toResponseHiddenRange(PostitHiddenRangesUpdateResponse.HiddenRange hiddenRange);
    
    PostitHiddenRangesUpdateResponse.HiddenRange toHiddenRangeUpdateResponseHiddenRange(PostitResponse.HiddenRange hiddenRange);

    @Mapping(target = "updatedAt", ignore = true)
    PostitHiddenRangesUpdateResponse toHiddenRangesUpdateResponse(PostitResponse response);
}
package com.omnibus.domain.obituary.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.omnibus.domain.obituary.ObituaryContact;
import com.omnibus.domain.users.Users;
import com.omnibus.presentation.rest.obituary.dto.ObituaryContactResponse;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface ObituaryContactMapper {

    @Mapping(target = "id", expression = "java(obituaryContact.getId().toString())")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "phoneNumber", target = "phoneNumber")
    @Mapping(source = "targetUser", target = "omnibusUser")
    ObituaryContactResponse toResponse(ObituaryContact obituaryContact);

    @Mapping(target = "userId", expression = "java(user.getId().toString())")
    @Mapping(source = "userCode", target = "userCode")
    ObituaryContactResponse.OmnibusUser toOmnibusUser(Users user);
}
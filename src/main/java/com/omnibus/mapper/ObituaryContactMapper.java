package com.omnibus.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.omnibus.domain.ObituaryContact;
import com.omnibus.domain.users.Users;
import com.omnibus.dto.obituary.ObituaryContactResponse;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface ObituaryContactMapper {

    @Mapping(target = "id", expression = "java(obituaryContact.getId().toString())")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "phoneNumber", target = "phoneNumber")
    @Mapping(source = "targetUser", target = "user")
    ObituaryContactResponse toResponse(ObituaryContact obituaryContact);

    @Mapping(target = "id", expression = "java(user.getId().toString())")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "publicIdentifier", target = "publicIdentifier")
    @Mapping(source = "profileImageUrl", target = "profileImageUrl")
    ObituaryContactResponse.UserInfo toUserInfo(Users user);
}
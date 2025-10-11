package com.omnibus.domain.relation.converter;

import com.omnibus.domain.relation.constant.Status;

import jakarta.persistence.AttributeConverter;

public class StatusConverter implements AttributeConverter<Status, String>{

    @Override
    public String convertToDatabaseColumn(Status attribute) {
        return attribute.getStatus();
    }

    @Override
    public Status convertToEntityAttribute(String dbData) {
        return Status.of(dbData);
    }

}

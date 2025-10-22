package com.omnibus.domain.interior.converter;

import com.omnibus.domain.interior.constant.FloorType;

import jakarta.persistence.AttributeConverter;

public class FloorTypeConverter implements AttributeConverter<FloorType, String>{

    @Override
    public String convertToDatabaseColumn(FloorType attribute) {
        return attribute.getType();
    }

    @Override
    public FloorType convertToEntityAttribute(String dbData) {
        return FloorType.of(dbData);
    }

}

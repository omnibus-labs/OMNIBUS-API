package com.omnibus.common.converter;

import com.omnibus.constant.Gender;

import jakarta.persistence.AttributeConverter;

public class GenderTypeConverter implements AttributeConverter<Gender, String>{

    @Override
    public String convertToDatabaseColumn(Gender attribute) {
        return attribute.getGenderType().toString();
    }

    @Override
    public Gender convertToEntityAttribute(String dbData) {
       return Gender.of(dbData);
    }
    
}

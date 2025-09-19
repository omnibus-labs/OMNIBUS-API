package com.omnibus.domain.common.converter;

import com.omnibus.domain.users.constant.Gender;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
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

package com.omnibus.common.converter;

import com.omnibus.constant.SecretsType;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class SecretsTypeConverter implements AttributeConverter<SecretsType, String>{

    @Override
    public String convertToDatabaseColumn(SecretsType attribute) {
        return attribute.getType();
    }

    @Override
    public SecretsType convertToEntityAttribute(String dbData) {
        return SecretsType.of(dbData);
    }

}

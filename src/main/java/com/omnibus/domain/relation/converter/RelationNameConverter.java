package com.omnibus.domain.relation.converter;

import com.omnibus.domain.relation.constant.RelationName;

import jakarta.persistence.AttributeConverter;

public class RelationNameConverter implements AttributeConverter<RelationName, String>{

    @Override
    public String convertToDatabaseColumn(RelationName attribute) {
        return attribute.getRelationName();
    }

    @Override
    public RelationName convertToEntityAttribute(String dbData) {
       return RelationName.of(dbData);
    }

}

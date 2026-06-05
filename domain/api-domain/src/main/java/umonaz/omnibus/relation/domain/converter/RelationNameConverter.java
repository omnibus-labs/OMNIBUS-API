package umonaz.omnibus.relation.domain.converter;

import jakarta.persistence.AttributeConverter;
import umonaz.omnibus.relation.domain.model.constant.RelationName;

public class RelationNameConverter implements AttributeConverter<RelationName, String> {

    @Override
    public String convertToDatabaseColumn(RelationName attribute) {
        return attribute.getRelationName();
    }

    @Override
    public RelationName convertToEntityAttribute(String dbData) {
        return RelationName.of(dbData);
    }
}

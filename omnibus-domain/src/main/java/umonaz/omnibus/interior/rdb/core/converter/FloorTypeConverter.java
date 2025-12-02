package umonaz.omnibus.interior.rdb.core.converter;

import jakarta.persistence.AttributeConverter;
import umonaz.omnibus.interior.rdb.core.constant.FloorType;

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



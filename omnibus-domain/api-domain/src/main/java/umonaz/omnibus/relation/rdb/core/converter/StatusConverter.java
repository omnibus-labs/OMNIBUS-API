package umonaz.omnibus.relation.rdb.core.converter;

import jakarta.persistence.AttributeConverter;
import umonaz.omnibus.relation.rdb.core.constant.Status;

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

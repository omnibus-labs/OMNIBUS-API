package umonaz.omnibus.relation.domain.converter;

import jakarta.persistence.AttributeConverter;
import umonaz.omnibus.relation.domain.model.constant.Status;

public class StatusConverter implements AttributeConverter<Status, String> {

    @Override
    public String convertToDatabaseColumn(Status attribute) {
        return attribute.getStatus();
    }

    @Override
    public Status convertToEntityAttribute(String dbData) {
        return Status.of(dbData);
    }
}

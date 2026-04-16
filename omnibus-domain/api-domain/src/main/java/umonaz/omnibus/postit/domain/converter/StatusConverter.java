package umonaz.omnibus.postit.domain.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import umonaz.omnibus.postit.domain.model.constant.Status;

@Converter
public class StatusConverter implements AttributeConverter<Status, String> {

    @Override
    public String convertToDatabaseColumn(Status attribute) {
        return attribute.getType();
    }

    @Override
    public Status convertToEntityAttribute(String dbData) {
        return Status.of(dbData);
    }
}

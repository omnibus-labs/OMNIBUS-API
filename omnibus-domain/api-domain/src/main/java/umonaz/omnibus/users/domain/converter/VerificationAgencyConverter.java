package umonaz.omnibus.users.domain.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;

@Converter
public class VerificationAgencyConverter implements AttributeConverter<VerificationAgency, String>{

    @Override
    public String convertToDatabaseColumn(VerificationAgency attribute) {
        return attribute.getAgency().toString();
    }

    @Override
    public VerificationAgency convertToEntityAttribute(String dbData) {
        return VerificationAgency.of(dbData);
    }

}

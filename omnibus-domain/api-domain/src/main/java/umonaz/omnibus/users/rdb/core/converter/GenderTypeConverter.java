package umonaz.omnibus.users.rdb.core.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import umonaz.omnibus.users.rdb.core.constant.Gender;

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

package umonaz.omnibus.secrets.rdb.core.converter;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import umonaz.omnibus.secrets.rdb.core.constant.SecretsType;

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

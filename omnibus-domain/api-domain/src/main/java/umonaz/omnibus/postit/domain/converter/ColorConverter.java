package umonaz.omnibus.postit.domain.converter;


import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import umonaz.omnibus.postit.domain.model.constant.Color;

@Converter
public class ColorConverter implements AttributeConverter<Color,String> {

    @Override
    public String convertToDatabaseColumn(Color attribute) {
        return attribute.getValue();
    }

    @Override
    public Color convertToEntityAttribute(String dbData) {
        return Color.of( dbData );
    }
}

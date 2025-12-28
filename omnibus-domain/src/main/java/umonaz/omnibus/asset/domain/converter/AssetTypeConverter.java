package umonaz.omnibus.asset.domain.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import umonaz.omnibus.asset.domain.model.constant.AssetType;

@Converter
public class AssetTypeConverter implements AttributeConverter<AssetType, String>{

    @Override
    public String convertToDatabaseColumn(AssetType attribute) {
        return attribute.getAssetCode().toString();
    }

    @Override
    public AssetType convertToEntityAttribute(String dbData) {
        return AssetType.of( dbData );
    }
    

}

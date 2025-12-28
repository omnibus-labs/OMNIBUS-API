package umonaz.omnibus.asset.domain.model.constant;

import java.util.stream.Stream;

import umonaz.omnibus.asset.core.error.AssetErrorCode;
import umonaz.omnibus.asset.domain.converter.AssetTypeConverterException;

public enum AssetCode {

    STATIC_PAINT, STATIC_HANDLE , STATIC_SIGN, STATIC_ROOM_BACKGROUND, STATIC_ROOM_ITEMS , SERVICE;

    public static AssetCode of( String code ){

        return Stream.of( values() )
                     .filter( assetCode -> assetCode.toString().equalsIgnoreCase( code ) )
                     .findAny()
                     .orElseThrow(() -> new AssetTypeConverterException( AssetErrorCode.ASSET_CONVERT_ERROR , "이미지 저장 중에 오류가 발생했습니다.") );
    }
    
}

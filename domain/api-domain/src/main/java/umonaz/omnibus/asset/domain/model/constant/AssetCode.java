package umonaz.omnibus.asset.domain.model.constant;

import java.util.stream.Stream;
import umonaz.omnibus.asset.domain.converter.AssetTypeConverterException;
import umonaz.omnibus.asset.exception.AssetErrorCode;

public enum AssetCode {
    STATIC_PAINT,
    STATIC_HANDLE,
    STATIC_SIGN,
    STATIC_WALL,
    STATIC_FLOOR,
    STATIC_ROOM_BACKGROUND,
    STATIC_ROOM_ITEMS,
    STATIC_FLYER,
    SERVICE;

    public static AssetCode of(String code) {

        return Stream.of(values())
                .filter(assetCode -> assetCode.toString().equalsIgnoreCase(code))
                .findAny()
                .orElseThrow(() ->
                        new AssetTypeConverterException(AssetErrorCode.ASSET_CONVERT_ERROR, "이미지 저장 중에 오류가 발생했습니다."));
    }
}

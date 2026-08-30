package umonaz.omnibus.asset.domain.model.constant;

import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.asset.domain.converter.AssetTypeConverterException;
import umonaz.omnibus.asset.exception.AssetErrorCode;
import umonaz.omnibus.constant.required.RequiredBucketName;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum AssetType {
    STATIC_PAINT(RequiredBucketName.PAINT, AssetCode.STATIC_PAINT),
    STATIC_HANDLE(RequiredBucketName.HANDLE, AssetCode.STATIC_HANDLE),
    STATIC_SIGN(RequiredBucketName.SIGN, AssetCode.STATIC_SIGN),
    STATIC_WALL(RequiredBucketName.ROOM_WALL, AssetCode.STATIC_WALL),
    STATIC_FLOOR(RequiredBucketName.ROOM_FLOOR, AssetCode.STATIC_FLOOR),
    STATIC_ROOM_BACKGROUND(RequiredBucketName.ROOM_BACKGROUND, AssetCode.STATIC_ROOM_BACKGROUND),
    STATIC_ROOM_ITEMS(RequiredBucketName.ROOM_ITEMS, AssetCode.STATIC_ROOM_ITEMS),
    STATIC_FLYER(RequiredBucketName.FLYER, AssetCode.STATIC_FLYER),

    SERVICE(RequiredBucketName.SERVICE, AssetCode.SERVICE);

    private final RequiredBucketName requiredBucketName;

    private final AssetCode assetCode;

    public static AssetType of(String assetCode) {

        AssetCode code = AssetCode.of(assetCode);

        return Stream.of(values())
                .filter(assetType -> assetType.getAssetCode().equals(code))
                .findAny()
                .orElseThrow(() ->
                        new AssetTypeConverterException(AssetErrorCode.ASSET_CONVERT_ERROR, "이미지 저장 중에 오류가 발생했습니다."));
    }

    public static AssetType of(RequiredBucketName requiredBucketName) {

        return Stream.of(values())
                .filter(assetType -> requiredBucketName.equals(assetType.getRequiredBucketName()))
                .findAny()
                .orElseThrow(() ->
                        new AssetTypeConverterException(AssetErrorCode.ASSET_CONVERT_ERROR, "이미지 저장 중에 오류가 발생했습니다."));
    }
}

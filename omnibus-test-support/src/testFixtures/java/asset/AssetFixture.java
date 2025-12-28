package asset;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.domain.model.constant.AssetType;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum AssetFixture {

    예시_이미지_1(
        Asset.builder()
             .contentType("image/png")
             .fileName("testFile")
             .assetType(AssetType.SERVICE)
             .encryptFileName("encryptedTestFile")
             .fullURI("http://localhost/images/encryptedTestFile")
             .build()
    );

    private final Asset asset;

}

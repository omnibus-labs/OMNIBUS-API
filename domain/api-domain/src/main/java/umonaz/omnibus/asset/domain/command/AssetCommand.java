package umonaz.omnibus.asset.domain.command;

import java.util.UUID;
import lombok.Builder;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.domain.model.constant.AssetType;
import umonaz.omnibus.file.UploadFile;

/**
 * @param uploaderId 업로드한 사용자. 소유자 개념이 없는 경로(시드 등)에서는 null.
 */
@Builder
public record AssetCommand(UploadFile file, String prefixPath, UUID uploaderId) {

    public Asset toEntity() {
        return Asset.builder()
                .contentType(file.contentType())
                .assetType(AssetType.SERVICE)
                .fileName(file.uuidFileName())
                .encryptFileName(file.encryptFileName())
                .fullURI(prefixPath.concat(file.encryptFileName()))
                .uploaderId(uploaderId)
                .fileSize(file.getSize())
                .build();
    }
}

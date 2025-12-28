package umonaz.omnibus.asset.domain.command;

import lombok.Builder;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.domain.model.constant.AssetType;
import umonaz.omnibus.file.UploadFile;

@Builder
public record AssetCommmand(
    UploadFile file,
    String prefixPath 
) {

    public Asset toEntity(){
        return Asset.builder()
                    .contentType(file.contentType())
                    .assetType( AssetType.SERVICE )
                    .fileName(file.uuidFileName())
                    .encryptFileName(file.encryptFileName())
                    .fullURI(prefixPath.concat(file.encryptFileName()))
                    .build();
    }

}


package umonaz.omnibus.asset.rdb.command;

import lombok.Builder;
import umonaz.omnibus.asset.rdb.entity.Asset;
import umonaz.omnibus.file.UploadFile;

@Builder
public record AssetsCommmand(
    UploadFile file,
    String prefixPath 
) {

    public Asset toEntity(){
        return Asset.builder()
                     .contentType(file.contentType())
                     .fileName(file.uuidFileName())
                     .encryptFileName(file.encryptFileName())
                     .fullURI(prefixPath.concat(file.encryptFileName()))
                     .build();
    }

}


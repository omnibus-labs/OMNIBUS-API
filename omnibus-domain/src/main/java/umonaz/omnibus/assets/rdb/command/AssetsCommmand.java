package umonaz.omnibus.assets.rdb.command;

import lombok.Builder;
import umonaz.omnibus.assets.rdb.entity.Assets;
import umonaz.omnibus.utils.file.UploadFile;

@Builder
public record AssetsCommmand(
    UploadFile file,
    String fullUrl
) {

    public Assets toEntity(){
        return Assets.builder()
                     .contentType(file.contentType())
                     .fileName(file.uuidFileName())
                     .encryptFileName(file.encryptFileName())
                     .fullUrl(fullUrl)
                     .build();
    }

}


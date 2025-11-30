package umonaz.omnibus.assets.rdb.command;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import umonaz.omnibus.assets.rdb.entity.Assets;
import umonaz.omnibus.utils.FileManageMent;
import umonaz.omnibus.utils.file.UploadFile;

@Getter
@RequiredArgsConstructor
@Builder
@ToString
public class AssetsCommmand {
    private final UploadFile file;
    private final String fullUrl;

    public static AssetsCommmand of(UploadFile file){
        return AssetsCommmand.builder()
                           .file(file)
                           .fullUrl(FileManageMent.getPath(file))
                           .build();
    }

    public Assets toEntity(){
        return Assets.builder()
                     .contentType(file.contentType())
                     .fileName(file.uuidFileName())
                     .encryptFileName(file.encryptFileName())
                     .fullUrl(fullUrl)
                     .build();
    }

}

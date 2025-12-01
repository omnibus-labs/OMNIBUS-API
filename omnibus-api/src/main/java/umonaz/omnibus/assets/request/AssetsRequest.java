package umonaz.omnibus.assets.request;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import umonaz.omnibus.assets.rdb.command.AssetsCommmand;
import umonaz.omnibus.utils.FileManageMent;
import umonaz.omnibus.utils.file.UploadFile;

@Getter
@RequiredArgsConstructor
@Builder
@ToString
public class AssetsRequest {
    private final UploadFile file;
    private final String fullUrl;

    public static AssetsRequest of(UploadFile file){
        return AssetsRequest.builder()
                           .file(file)
                           .fullUrl(FileManageMent.getPath(file).concat(file.encryptFileName()))
                           .build();
    }

    public AssetsCommmand toCommmand(){
        return AssetsCommmand.builder()
                             .file(file)
                             .fullUrl(fullUrl)
                             .build();
    }
}

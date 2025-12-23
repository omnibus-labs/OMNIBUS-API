package umonaz.omnibus.api.assets.request;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import umonaz.omnibus.asset.rdb.command.AssetsCommmand;
import umonaz.omnibus.file.UploadFile;

@Getter
@RequiredArgsConstructor
@Builder
@ToString
public class AssetsRequest {
    private final UploadFile file;

    public AssetsCommmand toCommmand(){
        return AssetsCommmand.builder()
                             .file(file)
                             .build();
    }
}

package umonaz.omnibus.api.asset.request;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import umonaz.omnibus.asset.domain.command.AssetCommand;
import umonaz.omnibus.file.UploadFile;

@Getter
@RequiredArgsConstructor
@Builder
@ToString
public class AssetsRequest {
    private final UploadFile file;

    public AssetCommand toCommmand(){
        return AssetCommand.builder()
                             .file(file)
                             .build();
    }
}

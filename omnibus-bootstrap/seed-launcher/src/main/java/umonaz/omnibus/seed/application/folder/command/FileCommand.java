package umonaz.omnibus.seed.application.folder.command;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import org.springframework.core.io.Resource;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.file.ImageFile;
import umonaz.omnibus.seed.common.constant.template.ResourceTemplate;
import umonaz.omnibus.seed.util.ResourceTemplateProvider;

@Getter
@Builder
@ToString(exclude = {"file", "asset"})
public final class FileCommand{
    private final byte[] file;
    private final ResourceTemplate resourceTemplate;
    private final Asset asset;

    public static FileCommand of( final Resource resource, final byte[] fileBytes, final String prefixPath ){
        ImageFile imageFile = ImageFile.of( resource );
        Timestamp now = Timestamp.from(Instant.now());
        
        return FileCommand.builder()
                          .file( fileBytes )
                          .resourceTemplate( ResourceTemplateProvider.ofInstant(resource.getFilename()) )
                          .asset(  
                            Asset.builder()
                                 .id( UUID.randomUUID() )
                                 .contentType( imageFile.contentType() )
                                 .fileName( imageFile.uuidFileName() )
                                 .encryptFileName( imageFile.encryptFileName() )
                                 .fullURI( prefixPath.concat(imageFile.encryptFileName()) )
                                 .createdAt( now )
                                 .updatedAt( now )
                                 .build()
                          )
                          .build();
    }

}
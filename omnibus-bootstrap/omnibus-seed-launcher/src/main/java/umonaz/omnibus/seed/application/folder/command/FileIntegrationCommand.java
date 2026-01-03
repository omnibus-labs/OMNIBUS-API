package umonaz.omnibus.seed.application.folder.command;

import java.util.Map;
import java.util.stream.Stream;
import lombok.Builder;
import umonaz.omnibus.constant.required.RequiredBucketName;
import umonaz.omnibus.seed.common.constant.image.ImageDescriptor;

@Builder
public record FileIntegrationCommand(
    FileCommand fileCommand,
    RequiredBucketName requiredBucketName
) {

    public static Stream<FileIntegrationCommand> of(final Map.Entry<RequiredBucketName, Map<ImageDescriptor,FileCommand>> entrySets) {
        return entrySets.getValue().values().stream() 
                                            .map(
                                                 fileCommand -> FileIntegrationCommand.builder()
                                                                                      .fileCommand( fileCommand )
                                                                                      .requiredBucketName( entrySets.getKey() )
                                                                                      .build()
                                                 );
    }
}

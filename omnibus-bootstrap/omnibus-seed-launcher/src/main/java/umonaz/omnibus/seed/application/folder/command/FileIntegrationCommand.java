package umonaz.omnibus.seed.application.folder.command;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import lombok.Builder;
import umonaz.omnibus.constant.required.RequiredBucketName;

@Builder
public record FileIntegrationCommand(
    FileCommand fileCommand,
    RequiredBucketName requiredBucketName
) {

    public static Stream<FileIntegrationCommand> of(final Map.Entry<RequiredBucketName, List<FileCommand>> entrySets) {
        return entrySets.getValue().stream() 
                                   .map(
                                        fileCommand -> FileIntegrationCommand.builder()
                                                                             .fileCommand( fileCommand )
                                                                             .requiredBucketName( entrySets.getKey() )
                                                                             .build()
                                        );
    }
}

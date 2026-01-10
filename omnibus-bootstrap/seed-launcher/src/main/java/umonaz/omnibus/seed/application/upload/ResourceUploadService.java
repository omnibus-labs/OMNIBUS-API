package umonaz.omnibus.seed.application.upload;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.tongfei.progressbar.ProgressBarStyle;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import umonaz.omnibus.constant.required.RequiredBucketName;
import umonaz.omnibus.seed.application.folder.command.FileCommand;
import umonaz.omnibus.seed.common.constant.image.ImageDescriptor;
import umonaz.omnibus.seed.util.ProgressBarProvider;

public interface ResourceUploadService {

    //progress bar style
    final static ProgressBarStyle UPLOAD_MANAGE_PROGRESS_BAR_STYLE = ProgressBarStyle.builder()
                                                                                     .refreshPrompt("\r")
                                                                                     .leftBracket("│\u001b[32m")
                                                                                     .delimitingSequence("")
                                                                                     .rightBracket("\u001b[0m│")
                                                                                     .block('█')
                                                                                     .space(' ')
                                                                                     .fractionSymbols(" ▏▎▍▌▋▊▉")
                                                                                     .rightSideFractionSymbol(' ')
                                                                                     .build();

    final static ProgressBarStyle UPLOAD_PROGRESS_BAR_STYLE = ProgressBarStyle.builder()
                                                                              .refreshPrompt("\r")
                                                                              .leftBracket("│\u001b[34m")
                                                                              .delimitingSequence("")
                                                                              .rightBracket("\u001b[0m│")
                                                                              .block('█')
                                                                              .space(' ')
                                                                              .fractionSymbols(" ▏▎▍▌▋▊▉")
                                                                              .rightSideFractionSymbol(' ')
                                                                              .build();

    public void execute( final Map<RequiredBucketName, Map<ImageDescriptor,FileCommand>> fileDescriptorMap );
    
    @Service
    @Slf4j
    @RequiredArgsConstructor
    class ResourceUploadServiceImpl implements ResourceUploadService{

        private final S3Client s3Client;

        @Override
        public void execute( final Map<RequiredBucketName, Map<ImageDescriptor,FileCommand>> fileDescriptorMap ) {
            ProgressBarProvider uploadManageProgressBarProvider = ProgressBarProvider.of( "자원 업로드", UPLOAD_MANAGE_PROGRESS_BAR_STYLE );

            uploadManageProgressBarProvider.execute( fileDescriptorMap.keySet() , name -> {

                List<FileCommand> fileCommands = fileDescriptorMap.get( name ).values().stream().toList();

                if( Objects.nonNull( fileCommands ) && !fileCommands.isEmpty() ){

                    ProgressBarProvider uploadProgressBarProvider = ProgressBarProvider.of( name.getBucketName() , UPLOAD_PROGRESS_BAR_STYLE );

                    uploadProgressBarProvider.execute( fileCommands , fileDescriptor -> {
                    PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                                                                        .bucket( name.getBucketName() )
                                                                        .key( fileDescriptor.getAsset().getFileName() )
                                                                        .build();
                    
                    s3Client.putObject( putObjectRequest, RequestBody.fromBytes( fileDescriptor.getFile() ));

                    });
                }

            });

        }
    }
} 

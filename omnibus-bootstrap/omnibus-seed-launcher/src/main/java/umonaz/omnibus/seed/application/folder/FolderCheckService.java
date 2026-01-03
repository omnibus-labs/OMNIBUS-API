package umonaz.omnibus.seed.application.folder;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;
import me.tongfei.progressbar.ProgressBarStyle;
import umonaz.omnibus.constant.required.RequiredBucketName;
import umonaz.omnibus.seed.application.folder.command.FileCommand;
import umonaz.omnibus.seed.common.constant.image.ImageDescriptor;
import umonaz.omnibus.seed.util.ProgressBarProvider;

public interface FolderCheckService {


    //progress bar style
    final static ProgressBarStyle FILE_CHECK_PROGRESS_BAR_STYLE = ProgressBarStyle.builder()
                                                                                  .refreshPrompt("\r")
                                                                                  .leftBracket("│\u001b[33m")
                                                                                  .delimitingSequence("")
                                                                                  .rightBracket("\u001b[0m│")
                                                                                  .block('█')
                                                                                  .space(' ')
                                                                                  .fractionSymbols(" ▏▎▍▌▋▊▉")
                                                                                  .rightSideFractionSymbol(' ')
                                                                                  .build();


    public Map<RequiredBucketName, Map<ImageDescriptor,FileCommand>> execute();


    @Service
    @Slf4j
    class FolderCheckServiceImpl implements FolderCheckService{

        private final String prefixPath;

        public FolderCheckServiceImpl( @Value("${asset.full-url}") String prefixPath ) {
            this.prefixPath = prefixPath;
        }

        @Override
        public Map<RequiredBucketName, Map<ImageDescriptor,FileCommand>> execute() {

            ProgressBarProvider progressBarProvider = ProgressBarProvider.of( "필요한 서버 자원 확인", FILE_CHECK_PROGRESS_BAR_STYLE );

            Map<RequiredBucketName, Map<ImageDescriptor,FileCommand>> fileDescriptorMap = new HashMap<RequiredBucketName, Map<ImageDescriptor,FileCommand>>();

            progressBarProvider.execute( RequiredBucketName.values() , requiredBucketName -> {

                final String folderName = requiredBucketName.getFolderName().getFolderName();

                ClassPathResource classPathResource = new ClassPathResource( folderName );

                if( !classPathResource.exists() ){
                    log.error("리소스 생성에 필요한 서버 자원[폴더: {}]이 존재하지 않습니다.", requiredBucketName.getFolderName() );
                    throw new IllegalArgumentException("리소스 생성에 필요한 서버 자원이 존재하지 않습니다.");
                }

                if( !fileDescriptorMap.containsKey( requiredBucketName ) ){
                    fileDescriptorMap.put( requiredBucketName, new HashMap<ImageDescriptor,FileCommand>() );
                }

                PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
                try {
                    Resource[] resources = resolver.getResources( requiredBucketName.getFolderName().getFolderName().concat("/*") );
                    for( Resource resource : resources ){
                        byte[] fileBytes = resource.getInputStream().readAllBytes();
                        FileCommand fileDescriptor = FileCommand.of( resource, fileBytes, prefixPath );
                        fileDescriptorMap.get( requiredBucketName ).put( ImageDescriptor.of(resource.getFilename()), fileDescriptor );
                    }

                } catch (IOException e) {
                    e.printStackTrace();
                    log.error("서버 자원[폴더: {}] 확인 중 오류가 발생했습니다. Error Message: {}", requiredBucketName.getFolderName(), e.getMessage() );
                    throw new IllegalArgumentException("서버 자원 확인 중 오류가 발생했습니다.");
                }
            });

            return fileDescriptorMap;
        }
    }
} 

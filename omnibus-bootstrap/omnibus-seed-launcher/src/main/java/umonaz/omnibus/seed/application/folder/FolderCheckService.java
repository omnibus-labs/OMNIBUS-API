package umonaz.omnibus.seed.application.folder;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import me.tongfei.progressbar.ProgressBarStyle;
import umonaz.omnibus.asset.rdb.command.AssetsCommmand;
import umonaz.omnibus.asset.rdb.entity.Asset;
import umonaz.omnibus.file.ImageFile;
import umonaz.omnibus.seed.common.constant.RequiredFolderName;
import umonaz.omnibus.seed.util.ProgressBarProvider;

public interface FolderCheckService {

    @Getter
    @Builder
    public class FileDescriptor{
        private final byte[] file;
        private final Asset asset;

        public static FileDescriptor of( final Resource resource, final byte[] fileBytes, final String prefixPath ){
            return FileDescriptor.builder()
                                 .file( fileBytes )
                                 .asset( 
                                    AssetsCommmand.builder()
                                                  .file( ImageFile.of(resource) )
                                                  .prefixPath(prefixPath)
                                                  .build().toEntity()
                                  )
                                 .build();
        }
    }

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


    public Map<String, List<FileDescriptor>> execute();


    @Service
    @Slf4j
    class FolderCheckServiceImpl implements FolderCheckService{

        private final String prefixPath;

        public FolderCheckServiceImpl( @Value("${asset.full-url}") String prefixPath ) {
            this.prefixPath = prefixPath;
        }

        @Override
        public Map<String, List<FileDescriptor>> execute() {
            ProgressBarProvider progressBarProvider = ProgressBarProvider.of( "필요한 서버 자원 확인", FILE_CHECK_PROGRESS_BAR_STYLE );

            Map<String, List<FileDescriptor> > fileDescriptorMap = new HashMap<String, List<FileDescriptor>>();

            progressBarProvider.execute( RequiredFolderName.values() , requiredFolderName -> {

                final String folderName = requiredFolderName.getFolderName();

                ClassPathResource classPathResource = new ClassPathResource( folderName );

                if( !classPathResource.exists() ){
                    log.error("리소스 생성에 필요한 서버 자원[폴더: {}]이 존재하지 않습니다.", requiredFolderName.getFolderName() );
                    throw new IllegalArgumentException("리소스 생성에 필요한 서버 자원이 존재하지 않습니다.");
                }

                if( !fileDescriptorMap.containsKey( folderName ) ){
                    fileDescriptorMap.put( folderName, new ArrayList<FileDescriptor>() );
                }

                PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
                try {
                    Resource[] resources = resolver.getResources( requiredFolderName.getFolderName().concat("/*") );
                    for( Resource resource : resources ){
                        byte[] fileBytes = resource.getInputStream().readAllBytes();

                        FileDescriptor fileDescriptor = FileDescriptor.of( resource, fileBytes, prefixPath );
                        fileDescriptorMap.get( folderName ).add( fileDescriptor );
                    }

                } catch (IOException e) {
                    e.printStackTrace();
                    log.error("서버 자원[폴더: {}] 확인 중 오류가 발생했습니다. Error Message: {}", requiredFolderName.getFolderName(), e.getMessage() );
                    throw new IllegalArgumentException("서버 자원 확인 중 오류가 발생했습니다.");
                }
            });

            return fileDescriptorMap;
        }
    }
} 

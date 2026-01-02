package umonaz.omnibus.seed.runner;

import java.util.Map;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import umonaz.omnibus.constant.required.RequiredBucketName;
import umonaz.omnibus.seed.application.bucket.BucketProvisioner;
import umonaz.omnibus.seed.application.folder.FolderCheckService;
import umonaz.omnibus.seed.application.folder.command.FileCommand;
import umonaz.omnibus.seed.application.upload.AssetProvisioner;
import umonaz.omnibus.seed.application.upload.DataBaseProvisioner;
import umonaz.omnibus.seed.application.upload.ResourceUploadService;
import umonaz.omnibus.seed.common.annotation.Runner;
import umonaz.omnibus.seed.common.constant.image.ImageDescriptor;

@Runner
@RequiredArgsConstructor
@Slf4j
public class ImageSeederRunner implements ApplicationRunner{

    private final BucketProvisioner ensureBucketInitializer;

    private final FolderCheckService folderCheckService;

    private final ResourceUploadService resourceUploadService;

    private final AssetProvisioner assetProvisioner;

    private final DataBaseProvisioner dataBaseProvisioner;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        
        //운영에 반드시 필요한 버킷이 존재하는지 확인하고, 존재하지 않는다면 생성
        ensureBucketInitializer.execute();

        //리소스 생성에 필요한 서버 자원(폴더)이 존재하는지 확인하고, 존재하지 않는다면 예외 발생
        Map<RequiredBucketName, Map<ImageDescriptor,FileCommand>> results = folderCheckService.execute();

        //서버 자원(폴더)을 버킷에 업로드
        resourceUploadService.execute( results );

        //데이터베이스에 자원(Asset) 반영
        assetProvisioner.execute( results );

        //데이터베이스에 모든 자원 반영
        dataBaseProvisioner.execute( results );
    }
    
}

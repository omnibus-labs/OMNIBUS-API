package umonaz.omnibus.seed.runner;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import umonaz.omnibus.seed.application.bucket.EnsureBucketService;
import umonaz.omnibus.seed.common.annotation.Runner;

@Runner
@RequiredArgsConstructor
@Slf4j
public class ImageSeederRunner implements ApplicationRunner{

    private final EnsureBucketService ensureBucketService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        
        if( ensureBucketService.execute() ){
            if( log.isInfoEnabled() ){
                log.info("운영에 필요한 버킷이 정상적으로 존재합니다.");
            }
        }
        else{
            log.error("운영에 필요한 버킷 확인 및 생성에 실패했습니다.");
            return;
        }

    }
    
}

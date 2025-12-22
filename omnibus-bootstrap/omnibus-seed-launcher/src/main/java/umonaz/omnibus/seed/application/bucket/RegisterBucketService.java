package umonaz.omnibus.seed.application.bucket;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import umonaz.omnibus.seed.application.bucket.constant.RequiredBucketName;

@Service
@RequiredArgsConstructor
@Slf4j
public class RegisterBucketService {

    private final S3AsyncClient s3AsyncClient;

    public void createBucket(final RequiredBucketName bucketName) {
        try{
            CreateBucketRequest createBucketRequest = CreateBucketRequest.builder()
                                                                         .bucket( bucketName.getBucketName() )
                                                                         .build();
            s3AsyncClient.createBucket(createBucketRequest).join();
            
        }
        catch(Exception e){
            log.error("버킷 생성 중 오류가 발생했습니다. Error Message: {}", e.getMessage());
            throw new IllegalArgumentException("버킷 생성 중 오류가 발생했습니다.");
        }
    }
}

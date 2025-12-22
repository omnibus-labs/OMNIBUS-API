package umonaz.omnibus.seed.application.bucket;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import umonaz.omnibus.seed.application.bucket.constant.RequiredBucketName;

@Service
@RequiredArgsConstructor
@Slf4j
public class CheckBucketService {

    private final S3AsyncClient s3AsyncClient;

    public boolean validateExistenceBucket(final RequiredBucketName bucketName) {
        try{
            
            //버킷 존재 유무 확인용 객체 생성
            HeadBucketRequest headBucketRequest = HeadBucketRequest.builder()
                                                                   .bucket( bucketName.getBucketName() )
                                                                   .build();

            //버킷 존재 유무 확인
            s3AsyncClient.headBucket(headBucketRequest).join();
            return true;
        }
        catch(Exception e){
            return false;
        }
    }
}


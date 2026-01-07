package umonaz.omnibus.seed.application.bucket;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.model.Bucket;
import software.amazon.awssdk.services.s3.model.Delete;
import software.amazon.awssdk.services.s3.model.DeleteBucketRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectsRequest;
import software.amazon.awssdk.services.s3.model.ListObjectVersionsRequest;
import software.amazon.awssdk.services.s3.model.ObjectIdentifier;

@Service
@RequiredArgsConstructor
@Slf4j
public class BucketDeletionService {

    private final S3AsyncClient s3AsyncClient;

    public void deleteAllBuckets() {
        try{

            s3AsyncClient.listBuckets().thenAccept(listBuckets -> {
                List<Bucket> buckets = listBuckets.buckets();
                for( Bucket bucket : buckets ){

                    String bucketName = bucket.name();

                    //끔살 방지
                    if( bucketName.contains("service") ){
                        continue;
                    }


                    deleteAllObjectsInBucket( bucketName ).thenAccept( bucketName_ -> {

                        DeleteBucketRequest deleteBucketRequest = DeleteBucketRequest.builder()
                                                                                     .bucket( bucketName_ )
                                                                                     .build();

                        s3AsyncClient.deleteBucket(deleteBucketRequest);
                    } );
                }
            }).join();
            
        }
        catch(Exception e){
            log.error("버킷 삭제 중 오류가 발생했습니다. Error Message: {}", e.getMessage());
            throw new IllegalArgumentException("버킷 삭제 중 오류가 발생했습니다.");
        }
    }

    private CompletableFuture<String> deleteAllObjectsInBucket( final String bucketName ){

        ListObjectVersionsRequest listObjectVersionsRequest = ListObjectVersionsRequest.builder()
                                                                                       .bucket( bucketName )
                                                                                       .build();

        
        return s3AsyncClient.listObjectVersions(listObjectVersionsRequest).thenCompose( res -> {
            
            List<ObjectIdentifier> batch = new ArrayList<ObjectIdentifier>();
            
            // 실제 버전들
            if( Objects.nonNull( res.versions() ) && !res.versions().isEmpty() ) {
                res.versions().forEach( version -> {
                    batch.add( ObjectIdentifier.builder()
                                               .key( version.key() ) 
                                               .versionId( version.versionId() )
                                               .build() );
                });
            }

            // delete marker들도 같이 제거
            if( Objects.nonNull( res.deleteMarkers() ) && !res.deleteMarkers().isEmpty() ) {
                res.deleteMarkers().forEach( deleteMarker -> {
                    batch.add( ObjectIdentifier.builder()
                                               .key( deleteMarker.key() ) 
                                               .versionId( deleteMarker.versionId() )
                                               .build() );
                });
            }

            if( !batch.isEmpty() ){
                DeleteObjectsRequest deleteObjectRequest = DeleteObjectsRequest.builder()
                                                                               .bucket( bucketName )
                                                                               .delete(Delete.builder().objects(batch).build())
                                                                               .build();

                s3AsyncClient.deleteObjects( deleteObjectRequest );
            }

            return CompletableFuture.completedFuture( bucketName );
        });                                                                               
    }
}

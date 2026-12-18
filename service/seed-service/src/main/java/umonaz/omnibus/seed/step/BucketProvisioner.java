package umonaz.omnibus.seed.step;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.Bucket;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.Delete;
import software.amazon.awssdk.services.s3.model.DeleteBucketRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectsRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.ListObjectVersionsRequest;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;
import software.amazon.awssdk.services.s3.model.ObjectIdentifier;
import software.amazon.awssdk.services.s3.model.S3Exception;
import umonaz.omnibus.constant.required.RequiredBucketName;
import umonaz.omnibus.seed.common.SeedException;
import umonaz.omnibus.seed.common.constant.progress.ProgressBarColorCode;
import umonaz.omnibus.seed.util.SeedProgress;

@Component
@RequiredArgsConstructor
@Slf4j
public class BucketProvisioner {

    private static final String PROTECTED_BUCKET_MARKER = "service";

    private final S3Client s3Client;

    @Value("${seed.reset-buckets:false}")
    private boolean resetBuckets;

    public void execute() {
        if (resetBuckets) {
            deleteAllBuckets();
        }

        for (String bucketName :
                SeedProgress.track("운영 버킷 확인 및 생성", ProgressBarColorCode.RED, "개", requiredBucketNames())) {
            createIfAbsent(bucketName);
        }
    }

    private static List<String> requiredBucketNames() {
        return Arrays.stream(RequiredBucketName.values())
                .map(RequiredBucketName::getBucketName)
                .distinct()
                .toList();
    }

    private void createIfAbsent(final String bucketName) {
        if (exists(bucketName)) {
            return;
        }

        try {
            s3Client.createBucket(
                    CreateBucketRequest.builder().bucket(bucketName).build());
        } catch (S3Exception e) {
            throw new SeedException("버킷 생성 중 오류가 발생했습니다: " + bucketName, e);
        }
    }

    private boolean exists(final String bucketName) {
        try {
            s3Client.headBucket(HeadBucketRequest.builder().bucket(bucketName).build());
            return true;
        } catch (NoSuchBucketException e) {
            return false;
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                return false;
            }
            throw new SeedException("버킷 확인 중 오류가 발생했습니다: " + bucketName, e);
        }
    }

    private void deleteAllBuckets() {
        try {
            List<String> targets = s3Client.listBuckets().buckets().stream()
                    .map(Bucket::name)
                    .filter(name -> !name.contains(PROTECTED_BUCKET_MARKER))
                    .toList();

            for (String bucketName : SeedProgress.track("버킷 초기화", ProgressBarColorCode.RED, "개", targets)) {
                deleteAllObjects(bucketName);
                s3Client.deleteBucket(
                        DeleteBucketRequest.builder().bucket(bucketName).build());
            }
        } catch (S3Exception e) {
            throw new SeedException("버킷 삭제 중 오류가 발생했습니다.", e);
        }
    }

    private void deleteAllObjects(final String bucketName) {
        ListObjectVersionsRequest request =
                ListObjectVersionsRequest.builder().bucket(bucketName).build();

        s3Client.listObjectVersionsPaginator(request).forEach(page -> {
            List<ObjectIdentifier> batch = new ArrayList<>();

            page.versions()
                    .forEach(version -> batch.add(ObjectIdentifier.builder()
                            .key(version.key())
                            .versionId(version.versionId())
                            .build()));

            page.deleteMarkers()
                    .forEach(marker -> batch.add(ObjectIdentifier.builder()
                            .key(marker.key())
                            .versionId(marker.versionId())
                            .build()));

            if (!batch.isEmpty()) {
                s3Client.deleteObjects(DeleteObjectsRequest.builder()
                        .bucket(bucketName)
                        .delete(Delete.builder().objects(batch).build())
                        .build());
            }
        });
    }
}

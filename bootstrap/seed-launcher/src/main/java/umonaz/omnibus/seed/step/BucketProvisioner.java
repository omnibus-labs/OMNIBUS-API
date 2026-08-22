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

/**
 * 운영에 필요한 버킷이 존재하는지 확인하고, 없으면 만든다.
 *
 * <p>비동기 클라이언트 대신 동기 S3Client 를 쓴다. 버킷 준비는 뒤 단계가 반드시 기다려야 하는 작업이라 어차피 전부 join 해야 하고, 그럴 바에는 future 를 흘려보내 삭제가
 * 끝나기 전에 다음 요청이 나가는 사고를 없애는 편이 낫다.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class BucketProvisioner {

    /** 이름에 이 조각이 들어간 버킷은 초기화 대상에서 뺀다. */
    private static final String PROTECTED_BUCKET_MARKER = "service";

    private final S3Client s3Client;

    /** 기본은 꺼져 있다. 켜면 보호 버킷을 뺀 모든 버킷을 통째로 지우고 처음부터 다시 만든다. */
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

    /** 여러 리소스 종류가 같은 버킷을 쓰므로 중복을 걷어낸다. */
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
            // MinIO 는 없는 버킷에 대해 NoSuchBucketException 으로 매핑되지 않는 404 를 주기도 한다.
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

    /** 버전과 삭제 마커를 모두 지운다. 한 번에 1000 개까지만 오므로 페이지를 끝까지 따라간다. */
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

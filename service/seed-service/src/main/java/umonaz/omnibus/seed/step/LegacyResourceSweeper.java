package umonaz.omnibus.seed.step;

import java.util.List;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.Delete;
import software.amazon.awssdk.services.s3.model.DeleteObjectsRequest;
import software.amazon.awssdk.services.s3.model.ObjectIdentifier;
import software.amazon.awssdk.services.s3.model.S3Exception;
import umonaz.omnibus.client.common.AmazonS3Properties;
import umonaz.omnibus.seed.common.SeedException;
import umonaz.omnibus.seed.common.constant.progress.ProgressBarColorCode;
import umonaz.omnibus.seed.util.SeedProgress;

/**
 * 회수 표시된 공용 자산의 오브젝트를 버킷에서 지운다.
 *
 * <p>옛 시드는 오브젝트 키를 실행마다 새로 뽑은 무작위 UUID 로 지었다. 그래서 시드를 돌릴 때마다 같은 이미지가 다른 키로 한 벌씩 더 올라갔고, 버킷에는 쓰지 않는
 * 사본이 쌓였다. 지금 시드는 키를 파일 이름에서 유도해 같은 파일을 다시 올리면 덮어쓸 뿐이라 더 늘지는 않지만, 이미 쌓인 것은 스스로 사라지지 않는다.
 *
 * <p>DB 는 마이그레이션(V2026.09.12)이 정리한다. 다만 마이그레이션은 버킷에 손을 댈 수 없고, 기존 회수 워커는 애플리케이션이 자산을 지울 때 뜨는 이벤트로만
 * 돌아 마이그레이션이 남긴 표시를 보지 못한다. 그래서 표시를 훑어 지우는 자리를 여기에 둔다.
 *
 * <p>대상은 「회수 표시가 있고 업로더가 없는」 자산뿐이다. 업로더가 없다는 것이 곧 시드가 넣은 서비스 공용 자산이라는 뜻이라, 사용자가 올린 파일은 표시가 있어도
 * 여기서 지우지 않는다. 그쪽은 기존 회수 워커의 몫이다.
 *
 * <p>몇 번을 돌려도 결과가 같다. 이미 없는 키를 지우는 것은 S3 에서 성공으로 처리된다.
 */
@Component
@RequiredArgsConstructor
public class LegacyResourceSweeper {

    /** DeleteObjects 한 번에 실을 수 있는 키의 상한. */
    private static final int DELETE_BATCH_SIZE = 1000;

    private static final String RECLAIMED_SEED_OBJECTS =
            """
            SELECT file_name
              FROM asset
             WHERE deleted_at IS NOT NULL
               AND uploader_id IS NULL
               AND file_name IS NOT NULL
            """;

    private final JdbcTemplate jdbcTemplate;

    private final S3Client s3Client;

    private final AmazonS3Properties amazonS3Properties;

    /**
     * @return 버킷에서 지운 오브젝트 수
     */
    public int execute() {
        List<String> keys = jdbcTemplate.queryForList(RECLAIMED_SEED_OBJECTS, String.class);

        if (keys.isEmpty()) {
            return 0;
        }

        List<List<String>> batches = partition(keys);

        for (List<String> batch : SeedProgress.track("옛 자원 정리", ProgressBarColorCode.RED, "묶음", batches)) {
            deleteBatch(batch);
        }

        return keys.size();
    }

    private void deleteBatch(final List<String> keys) {
        List<ObjectIdentifier> objects = keys.stream()
                .map(key -> ObjectIdentifier.builder().key(key).build())
                .toList();

        try {
            s3Client.deleteObjects(DeleteObjectsRequest.builder()
                    .bucket(amazonS3Properties.bucket())
                    .delete(Delete.builder().objects(objects).build())
                    .build());
        } catch (S3Exception e) {
            throw new SeedException("회수된 자원을 버킷에서 지우지 못했습니다.", e);
        }
    }

    static List<List<String>> partition(final List<String> keys) {
        return IntStream.range(0, (keys.size() + DELETE_BATCH_SIZE - 1) / DELETE_BATCH_SIZE)
                .mapToObj(index ->
                        keys.subList(index * DELETE_BATCH_SIZE, Math.min((index + 1) * DELETE_BATCH_SIZE, keys.size())))
                .toList();
    }
}

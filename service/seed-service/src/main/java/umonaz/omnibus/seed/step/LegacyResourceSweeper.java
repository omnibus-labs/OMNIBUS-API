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

@Component
@RequiredArgsConstructor
public class LegacyResourceSweeper {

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

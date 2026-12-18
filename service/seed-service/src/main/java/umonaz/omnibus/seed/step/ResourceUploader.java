package umonaz.omnibus.seed.step;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.async.AsyncRequestBody;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import umonaz.omnibus.client.common.AmazonS3Properties;
import umonaz.omnibus.seed.common.SeedException;
import umonaz.omnibus.seed.common.constant.progress.ProgressBarColorCode;
import umonaz.omnibus.seed.resource.SeedResource;
import umonaz.omnibus.seed.util.SeedProgress;

@Component
@RequiredArgsConstructor
@Slf4j
public class ResourceUploader {

    private final S3AsyncClient s3AsyncClient;

    private final AmazonS3Properties amazonS3Properties;

    public void execute(final List<SeedResource> resources) {
        if (resources.isEmpty()) {
            return;
        }

        try (SeedProgress progressBar = SeedProgress.bar("자원 업로드", ProgressBarColorCode.GREEN, "개", resources.size())) {

            CompletableFuture<?>[] uploads = resources.stream()
                    .map(resource -> upload(resource).thenRun(() -> {
                        progressBar.setExtraMessage(resource.fileName());
                        progressBar.step();
                    }))
                    .toArray(CompletableFuture[]::new);

            CompletableFuture.allOf(uploads).join();
        } catch (CompletionException e) {
            throw new SeedException("자원 업로드에 실패했습니다.", e.getCause());
        }
    }

    private CompletableFuture<?> upload(final SeedResource resource) {
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(amazonS3Properties.bucket())
                .key(resource.asset().getFileName())
                .contentType(resource.asset().getContentType())
                .build();

        return s3AsyncClient.putObject(request, AsyncRequestBody.fromBytes(resource.bytes()));
    }
}

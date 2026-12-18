package umonaz.omnibus.seed.resource;

import java.io.IOException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.domain.model.constant.AssetType;
import umonaz.omnibus.constant.required.RequiredBucketName;
import umonaz.omnibus.seed.common.SeedException;
import umonaz.omnibus.seed.util.SeedId;
import umonaz.omnibus.utils.Sha256Generator;

public record SeedResource(String fileName, RequiredBucketName bucket, byte[] bytes, Asset asset) {

    public static SeedResource of(
            final RequiredBucketName bucket, final Resource resource, final String assetUrlPrefix) {

        String fileName = resource.getFilename();
        UUID assetId = SeedId.of(SeedId.ASSET, fileName);
        String storedFileName = assetId.toString().concat(fileName);
        String encryptFileName = Sha256Generator.execute(storedFileName);
        Timestamp now = Timestamp.from(Instant.now());

        Asset asset = Asset.builder()
                .id(assetId)
                .contentType(contentTypeOf(resource))
                .fileName(storedFileName)
                .encryptFileName(encryptFileName)
                .fullURI(assetUrlPrefix.concat(encryptFileName))
                .assetType(AssetType.of(bucket))
                .createdAt(now)
                .updatedAt(now)
                .build();

        return new SeedResource(fileName, bucket, readBytes(resource), asset);
    }

    public static boolean isImage(final Resource resource) {
        return contentTypeOf(resource).startsWith("image/");
    }

    private static String contentTypeOf(final Resource resource) {
        return MediaTypeFactory.getMediaType(resource)
                .map(MediaType::toString)
                .orElse(MediaType.APPLICATION_OCTET_STREAM_VALUE);
    }

    private static byte[] readBytes(final Resource resource) {
        try (var inputStream = resource.getInputStream()) {
            return inputStream.readAllBytes();
        } catch (IOException e) {
            throw new SeedException("리소스를 읽지 못했습니다: " + resource.getFilename(), e);
        }
    }
}

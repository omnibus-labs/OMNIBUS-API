package umonaz.omnibus.client.common;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "spring.s3")
public record AmazonS3Properties(
    String accessKey,
    String secretKey,
    String endpoint,
    String bucket,
    Boolean local
) {
} 

package umonaz.omnibus.client.config;

import java.net.URI;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.S3Client;
import umonaz.omnibus.client.common.AmazonS3Properties;

@Configuration
@EnableConfigurationProperties(AmazonS3Properties.class)
@RequiredArgsConstructor
@Slf4j
public class AmazonS3Config {

    private final AmazonS3Properties amazonS3Properties;

    @Bean
    @ConditionalOnMissingBean(S3AsyncClient.class)
    S3AsyncClient s3AsyncClient(){

        log.info("amazonS3Properties: " + amazonS3Properties);

        //AwsBasicCredentials를 통해 자격 증명 생성
        AwsBasicCredentials awsBasicCredentials = AwsBasicCredentials.create(amazonS3Properties.accessKey(), amazonS3Properties.secretKey());

        return S3AsyncClient.builder()
                            //endpoint 설정
                            .endpointOverride(URI.create(amazonS3Properties.endpoint()))
                            .credentialsProvider(StaticCredentialsProvider.create(awsBasicCredentials))
                            .region(Region.AP_NORTHEAST_2)
                            .build();
    }

    @Bean
    @ConditionalOnMissingBean(S3Client.class)
    S3Client s3Client(){
        //AwsBasicCredentials를 통해 자격 증명 생성
        AwsBasicCredentials awsBasicCredentials = AwsBasicCredentials.create(amazonS3Properties.accessKey(), amazonS3Properties.secretKey());

        return S3Client.builder()
                       //endpoint 설정
                       .endpointOverride(URI.create(amazonS3Properties.endpoint()))
                       .credentialsProvider(StaticCredentialsProvider.create(awsBasicCredentials))
                       .region(Region.AP_NORTHEAST_2)
                       .build();
    }
}

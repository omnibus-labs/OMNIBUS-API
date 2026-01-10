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
import software.amazon.awssdk.services.s3.S3AsyncClientBuilder;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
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

        //AwsBasicCredentials를 통해 자격 증명 생성
        AwsBasicCredentials awsBasicCredentials = AwsBasicCredentials.create(amazonS3Properties.accessKey(), amazonS3Properties.secretKey());

        S3AsyncClientBuilder s3AsyncClientBuilder =  S3AsyncClient.builder()
                                                                  //endpoint 설정
                                                                  .endpointOverride(URI.create(amazonS3Properties.endpoint()))
                                                                  .credentialsProvider(StaticCredentialsProvider.create(awsBasicCredentials))
                                                                  .region(Region.AP_NORTHEAST_2);
        
        //로컬 환경 여부에 따른 클라이언트 빌더 설정
        /**
         * MinIO는 기본적으로 path-style URL 필요
           path-style URL 이란
           S3 요청 URL 형식 중 하나로
           ex) http://localhost:8091/mybucket/myobject

           반대 개념: virtual-host–style URL
           AWS S3 최신 방식:
           http://mybucket.s3.amazonaws.com/myobject
           즉, bucket이 host 앞에 붙는 방식.(기본 값)
         */
        if( amazonS3Properties.local() ){
            return s3AsyncClientBuilder.serviceConfiguration(
                configuration -> configuration.pathStyleAccessEnabled(true)
                                              .build()
            ).build();
        }

        return s3AsyncClientBuilder.build();
    }

    @Bean
    @ConditionalOnMissingBean(S3Client.class)
    S3Client s3Client(){
        //AwsBasicCredentials를 통해 자격 증명 생성
        AwsBasicCredentials awsBasicCredentials = AwsBasicCredentials.create(amazonS3Properties.accessKey(), amazonS3Properties.secretKey());

        S3ClientBuilder s3ClientBuilder =  S3Client.builder()
                                                   //endpoint 설정
                                                   .endpointOverride(URI.create(amazonS3Properties.endpoint()))
                                                   .credentialsProvider(StaticCredentialsProvider.create(awsBasicCredentials))
                                                   .region(Region.AP_NORTHEAST_2);
        
        //로컬 환경 여부에 따른 클라이언트 빌더 설정
        if( amazonS3Properties.local() ){
            return s3ClientBuilder.serviceConfiguration(
                configuration -> configuration.pathStyleAccessEnabled(true)
                                              .build()
            ).build();
        }
        return s3ClientBuilder.build();
    }
}

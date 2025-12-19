package umonaz.omnibus.client.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import umonaz.omnibus.client.common.AmazonS3Properties;

@Configuration
@EnableConfigurationProperties(AmazonS3Properties.class)
@Primary
public class AmazonS3Config {


}

package client.config;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Import;
import umonaz.omnibus.client.config.AmazonS3Config;

@EnableAutoConfiguration
@SpringBootConfiguration
@Import(AmazonS3Config.class)
public class TestConfig {

}

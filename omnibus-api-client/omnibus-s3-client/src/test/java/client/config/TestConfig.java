package client.config;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import umonaz.omnibus.client.config.AmazonS3Config;

@TestConfiguration
@Import(AmazonS3Config.class)
@SpringBootConfiguration
@EnableAutoConfiguration
public class TestConfig {

}

package client.common;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import lombok.extern.slf4j.Slf4j;
import umonaz.omnibus.client.common.AmazonS3Properties;
import umonaz.omnibus.client.config.AmazonS3Config;

@SpringBootTest
@Import(AmazonS3Config.class)
@SpringBootConfiguration
@EnableAutoConfiguration
@Slf4j
public class AmazonS3PropertiesTest {

    @Autowired
    AmazonS3Properties amazonS3Properties;

    @Test
    public void testAmazonS3PropertiesLoaded() {
        //then 
        Assertions.assertNotNull(amazonS3Properties.accessKey());
        Assertions.assertNotNull(amazonS3Properties.bucket());
        Assertions.assertNotNull(amazonS3Properties.endpoint());
        Assertions.assertNotNull(amazonS3Properties.secretKey());
    } 
}

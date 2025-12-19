package client.common;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;

import client.config.TestConfig;
import lombok.extern.slf4j.Slf4j;
import umonaz.omnibus.client.common.AmazonS3Properties;

@SpringBootTest
@ContextConfiguration(classes = TestConfig.class)
@Slf4j
public class AmazonS3PropertiesTest {

    @Autowired
    AmazonS3Properties amazonS3Properties;

    @Test
    public void testAmazonS3PropertiesLoaded() {
        log.info("properties: {}", amazonS3Properties);
    } 
}

package umonaz.omnibus.seed.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import umonaz.omnibus.client.config.AmazonS3Config;
import umonaz.omnibus.common.config.DataSourceConfig;

@Configuration
@Import(value = {DataSourceConfig.class, AmazonS3Config.class})
public class SeedConfig {

}

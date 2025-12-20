package umonaz.omnibus.seed.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import umonaz.omnibus.common.config.DataSourceConfig;

@Configuration
@Import(DataSourceConfig.class)
public class SeedConfig {

}

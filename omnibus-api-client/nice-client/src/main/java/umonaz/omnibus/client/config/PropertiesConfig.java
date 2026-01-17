package umonaz.omnibus.client.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import umonaz.omnibus.client.properties.NiceProperties;

@Configuration
@EnableConfigurationProperties( NiceProperties.class )
public class PropertiesConfig {

}

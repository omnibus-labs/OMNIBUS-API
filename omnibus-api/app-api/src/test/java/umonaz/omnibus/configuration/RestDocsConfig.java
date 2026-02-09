package umonaz.omnibus.configuration;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation;
import org.springframework.restdocs.mockmvc.RestDocumentationResultHandler;
import org.springframework.restdocs.operation.preprocess.Preprocessors;
import static org.springframework.restdocs.operation.preprocess.Preprocessors.*;

@TestConfiguration
public class RestDocsConfig {

    @Bean
    RestDocumentationResultHandler restDocumentationResultHandler() {
        return MockMvcRestDocumentation.document( 
            "{class-name}/{method-name}",
            Preprocessors.preprocessRequest( 
                Preprocessors.prettyPrint(),
                modifyUris().scheme("https")
                            .host("omnibus.docs.com")
                            .removePort()
                ),
           Preprocessors.preprocessResponse( Preprocessors.prettyPrint() )
        );
    }
}

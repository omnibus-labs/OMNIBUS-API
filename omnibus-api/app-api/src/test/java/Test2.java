import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.restdocs.RestDocumentationExtension;
import org.springframework.test.web.servlet.MockMvc;

import umonaz.omnibus.api.postits.controller.PostitsController;

@Import( configuration.RestDocsConfiguration.class )
@ExtendWith( RestDocumentationExtension.class )
@WebMvcTest( controllers = PostitsController.class )
public class Test2 {

    @Autowired
    MockMvc mockMvc;

    @Test
    public void test() {
        System.out.println("Hello, World!");
    }
}

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.restdocs.RestDocumentationExtension;

@ExtendWith( RestDocumentationExtension.class )
public class Test2 {

    @Test
    public void test() {
        System.out.println("Hello, World!");
    }
}

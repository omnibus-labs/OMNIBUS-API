package umonaz.omnibus.postit;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import umonaz.omnibus.advice.GlobalExceptionAdvice;

@SpringBootApplication
@Import(GlobalExceptionAdvice.class)
class ApiTestApplication {}

package umonaz.omnibus.seed;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

@SpringBootApplication
public class SeedApplication {

    public static void main(String[] args){
        new SpringApplicationBuilder(SeedApplication.class).web(WebApplicationType.NONE)
                                                                      .run(args);
    }
}

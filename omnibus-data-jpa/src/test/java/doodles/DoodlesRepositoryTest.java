package doodles;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import umonaz.omnibus.doodles.repository.DoodlesRepository;

@ActiveProfiles("test")
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@ContextConfiguration(classes = {DoodlesRepositoryTestJpaConfig.class})
@TestPropertySource(locations = "classpath:application-test.yml")
public class DoodlesRepositoryTest {

    @Autowired
    DoodlesRepository doodlesRepository;

    @Test
    public void test(){

    }
}

package doodles;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import umonaz.omnibus.doodle.domain.model.entity.Doodles;
import umonaz.omnibus.doodles.repository.DoodleRepository;
import umonaz.omnibus.door.rdb.entity.Door;
import user.fixtures.UserForDoodleFixtures;

@ActiveProfiles("test")
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@ContextConfiguration(classes = {DoodlesRepositoryTestJpaConfig.class})
@TestPropertySource(locations = "classpath:application-test.yml")
public class DoodlesRepositoryTest {

    @Autowired
    DoodleRepository doodlesRepository;

    @Test
    void 동시성_테스트() throws InterruptedException{
        //given
        Doodles doodles = Doodles.builder()
                                 .authorUser( UserForDoodleFixtures.낙서_대표_작성자.getUser() )
                                 .ownerDoor( Door.builder().id( UUID.randomUUID() ).user( UserForDoodleFixtures.낙서_대표_소유자.getUser() ).build() )
                                 .build();
        
        //when
        ExecutorService executorService = Executors.newFixedThreadPool(2);

        CountDownLatch latch = new CountDownLatch(2);

        executorService.submit(() -> {
            try{
                doodlesRepository.saveAndFlush(doodles);
            }
            catch(Exception e){
                e.printStackTrace();
            }
            finally{
                latch.countDown();
            }
        });

        latch.await(5, TimeUnit.SECONDS);
        executorService.shutdown();
        
    }
}

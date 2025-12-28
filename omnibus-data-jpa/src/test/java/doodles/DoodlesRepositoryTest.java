package doodles;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;

import jakarta.persistence.OptimisticLockException;
import umonaz.omnibus.doodle.domain.model.entity.Doodles;
import umonaz.omnibus.doodles.repository.DoodleRepository;
import umonaz.omnibus.door.rdb.entity.Door;
import umonaz.omnibus.users.rdb.entity.Users;
import umonaz.omnibus.users.repository.UserRepository;
import user.fixtures.UserForDoodleFixtures;

@ActiveProfiles("test")
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@ContextConfiguration(classes = {DoodlesRepositoryTestJpaConfig.class})
@TestPropertySource(locations = "classpath:application-test.yml")
@TestInstance(Lifecycle.PER_CLASS)
public class DoodlesRepositoryTest {

    @Autowired
    DoodleRepository doodlesRepository;

    @Autowired
    UserRepository userRepository;

    @Test
    void 동시성_테스트() throws InterruptedException{
        //given

        Users user1 = userRepository.save( UserForDoodleFixtures.낙서_대표_작성자.getUser() );

        Users user2 = userRepository.save( UserForDoodleFixtures.낙서_대표_소유자.getUser() );

        Doodles doodles = Doodles.builder()
                                 .authorUser( user1 )
                                 .ownerDoor( Door.builder().id( UUID.randomUUID() ).user( user2 ).build() )
                                 .build();
        
        //when
        ExecutorService executorService = Executors.newFixedThreadPool(2);

        CountDownLatch latch = new CountDownLatch(2);

        for( int a = 0; a < 2; a++ ){
            executorService.submit(() -> {
            //then
            Assertions.assertThrows(OptimisticLockException.class, () -> doodlesRepository.saveAndFlush(doodles) );
            
            latch.countDown();
            
        });
        }

        latch.await(5, TimeUnit.SECONDS);
        executorService.shutdown();
        
    }
}

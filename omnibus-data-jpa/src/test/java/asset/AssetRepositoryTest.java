package asset;

import java.lang.reflect.Field;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import lombok.extern.slf4j.Slf4j;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.repository.AssetRepository;


@ActiveProfiles("test")
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@ContextConfiguration(classes = {AssetRepositoryTestJpaConfig.class})
@TestPropertySource(locations = "classpath:application-test.yml")
@Slf4j
public class AssetRepositoryTest {

    @Autowired
    AssetRepository assetRepository;

    @Autowired
    PlatformTransactionManager transactionManager;

    @Test
    void 동시성_테스트() throws Exception{
        //given

        TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);

        Asset 예시_이미지_1 = AssetFixture.예시_이미지_1.getAsset();

        ExecutorService executorService = Executors.newFixedThreadPool(2);
        
        CountDownLatch latch = new CountDownLatch(2);

        //when
        transactionTemplate.execute( status -> {
            return assetRepository.saveAndFlush(예시_이미지_1);
        });
    

        executorService.submit(() -> {
            try{
                예시_이미지_1.assignFullURI("http://changed-uri.com/image1.png");

                Assertions.assertThrows(ObjectOptimisticLockingFailureException.class, () -> assetRepository.saveAndFlush(예시_이미지_1));
            } catch (Exception e){
                e.printStackTrace();
            } finally {
                latch.countDown();
            }
        });

        //then
        latch.await(5, TimeUnit.SECONDS);
        executorService.shutdown();
    }
}

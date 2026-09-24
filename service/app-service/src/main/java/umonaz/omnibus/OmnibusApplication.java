package umonaz.omnibus;

import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import umonaz.omnibus.utils.KstTime;

@SpringBootApplication
@EnableAsync
public class OmnibusApplication {

    /**
     * 기본 타임존을 KST 로 고정한다. 한국 사용자만 쓰는 서비스라 「지금」의 기준이 어디서든 같아야 한다.
     *
     * <p>컨테이너 환경변수({@code TZ}) 대신 여기서 잡는 것은 배포 설정을 빠뜨려도 동작이 달라지지 않게 하기 위해서다.
     * 로컬·스테이징·프로덕션이 저마다 다른 기준으로 도는 것이 시각 필드가 어긋나던 원인이었다.
     *
     * <p>응답에 적는 시각은 {@link KstTime} 이 존을 직접 들고 있어 이 설정과 무관하게 KST 다. 여기서 잡는 것은
     * {@code LocalDateTime.now()} 처럼 기본값을 읽어 가는 자리다.
     *
     * <p>{@code SpringApplication.run} 보다 먼저 잡아야 커넥션 풀·JPA 가 초기화되기 전에 반영된다.
     */
    static {
        TimeZone.setDefault(TimeZone.getTimeZone(KstTime.ZONE));
    }

    public static void main(String[] args) {
        SpringApplication.run(OmnibusApplication.class, args);
    }
}

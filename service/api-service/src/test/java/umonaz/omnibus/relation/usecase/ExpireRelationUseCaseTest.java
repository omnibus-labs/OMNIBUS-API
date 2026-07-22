package umonaz.omnibus.relation.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.relation.domain.policy.RelationRequestPolicy;
import umonaz.omnibus.relation.port.out.RelationWriterPort;

@ExtendWith(MockitoExtension.class)
@DisplayName("ExpireRelationUseCase")
class ExpireRelationUseCaseTest {

    private static final int REQUEST_TTL_DAYS = 30;

    @Mock
    private RelationWriterPort.Expirer relationExpirer;

    @Test
    @DisplayName("보관 기간(TTL) 이전 시각을 기준으로 만료 처리하고 건수를 반환한다")
    void expireOverdueRequests_passesTtlThreshold() {
        ExpireRelationUseCase expireRelationUseCase =
                new ExpireRelationUseCase(relationExpirer, new RelationRequestPolicy(REQUEST_TTL_DAYS, 3));
        given(relationExpirer.execute(any(Timestamp.class))).willReturn(7);

        int expiredCount = expireRelationUseCase.expireOverdueRequests();

        ArgumentCaptor<Timestamp> captor = ArgumentCaptor.forClass(Timestamp.class);
        then(relationExpirer).should().execute(captor.capture());
        Timestamp expected = Timestamp.from(Instant.now().minus(REQUEST_TTL_DAYS, ChronoUnit.DAYS));
        assertThat(captor.getValue()).isCloseTo(expected, 5_000L);
        assertThat(expiredCount).isEqualTo(7);
    }
}

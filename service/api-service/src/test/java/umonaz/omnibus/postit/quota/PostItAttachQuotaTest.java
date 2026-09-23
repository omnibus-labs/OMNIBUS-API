package umonaz.omnibus.postit.quota;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import umonaz.omnibus.postit.domain.model.entity.PostItAttachCredit;
import umonaz.omnibus.postit.domain.projection.PostItAttachEligibility;
import umonaz.omnibus.postit.exception.PostItDailyQuotaExceededException;
import umonaz.omnibus.postit.repository.PostItAttachCreditRepository;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.domain.model.entity.Users;

@ExtendWith(MockitoExtension.class)
@DisplayName("PostItAttachQuota — 포스트잇 일일 작성 한도 판정·차감")
class PostItAttachQuotaTest {

    @Mock
    private PostItAttachCreditRepository postItAttachCreditRepository;

    @Mock
    private RelationLoader relationLoader;

    private PostItAttachQuota quota;

    private Users author;
    private Users owner;

    @BeforeEach
    void setUp() {
        quota = new PostItAttachQuota(postItAttachCreditRepository, relationLoader, true);
        author = Users.builder().id(UUID.randomUUID()).name("작성자").build();
        owner = Users.builder().id(UUID.randomUUID()).name("문주인").build();
    }

    private void givenInyeon(final boolean inyeon) {
        given(relationLoader.existsAcceptedBetween(author.getId(), owner.getId()))
                .willReturn(inyeon);
    }

    private void givenFreeUsedToday(final boolean used) {
        given(postItAttachCreditRepository.existsByAuthorIdAndDoorOwnerIdAndFreeAttachedOn(
                        eq(author.getId()), eq(owner.getId()), any()))
                .willReturn(used);
    }

    private PostItAttachCredit paidCredit() {
        return PostItAttachCredit.purchased(author, owner, "mock_0001");
    }

    @Nested
    @DisplayName("차감")
    class Consume {

        @Test
        @DisplayName("인연이면 아무것도 보지도 쓰지도 않는다")
        void inyeon_isExempt() {
            givenInyeon(true);

            quota.consume(author, owner);

            verifyNoInteractions(postItAttachCreditRepository);
        }

        @Test
        @DisplayName("오늘 무료를 안 썼으면 무료 기록을 KST 오늘 날짜로 남기고 크레딧은 건드리지 않는다")
        void freeAvailable_recordsFree() {
            givenInyeon(false);
            givenFreeUsedToday(false);

            quota.consume(author, owner);

            ArgumentCaptor<PostItAttachCredit> captor = ArgumentCaptor.forClass(PostItAttachCredit.class);
            verify(postItAttachCreditRepository).saveAndFlush(captor.capture());
            assertThat(captor.getValue().getFreeAttachedOn()).isNotNull();
            assertThat(captor.getValue().getPaymentId()).isNull();
            assertThat(captor.getValue().isConsumed()).isTrue();
            verify(postItAttachCreditRepository, never()).lockOldestUnconsumedPaid(any(), any(), any());
        }

        @Test
        @DisplayName("무료를 썼고 크레딧이 있으면 가장 오래된 크레딧 하나를 쓴다")
        void freeUsed_consumesPaidCredit() {
            givenInyeon(false);
            givenFreeUsedToday(true);
            PostItAttachCredit credit = paidCredit();
            given(postItAttachCreditRepository.lockOldestUnconsumedPaid(eq(author.getId()), eq(owner.getId()), any()))
                    .willReturn(List.of(credit));

            quota.consume(author, owner);

            assertThat(credit.isConsumed()).isTrue();
            verify(postItAttachCreditRepository, never()).saveAndFlush(any());
        }

        @Test
        @DisplayName("무료를 썼고 크레딧도 없으면 postIt-010")
        void nothingLeft_throws() {
            givenInyeon(false);
            givenFreeUsedToday(true);
            given(postItAttachCreditRepository.lockOldestUnconsumedPaid(eq(author.getId()), eq(owner.getId()), any()))
                    .willReturn(List.of());

            assertThatThrownBy(() -> quota.consume(author, owner))
                    .isInstanceOf(PostItDailyQuotaExceededException.class);
        }

        @Test
        @DisplayName("잠금을 놓쳐 이미 쓴 크레딧이 오면 통과시키지 않는다")
        void alreadyConsumedCredit_throws() {
            givenInyeon(false);
            givenFreeUsedToday(true);
            PostItAttachCredit credit = paidCredit();
            credit.consume(LocalDateTime.now());
            given(postItAttachCreditRepository.lockOldestUnconsumedPaid(eq(author.getId()), eq(owner.getId()), any()))
                    .willReturn(List.of(credit));

            assertThatThrownBy(() -> quota.consume(author, owner))
                    .isInstanceOf(PostItDailyQuotaExceededException.class);
        }

        @Test
        @DisplayName("동시 요청이 먼저 무료를 기록해 유니크 키에 걸리면 500 이 아니라 postIt-010 으로 돌려보낸다")
        void concurrentFree_translatesToQuotaExceeded() {
            givenInyeon(false);
            givenFreeUsedToday(false);
            given(postItAttachCreditRepository.saveAndFlush(any()))
                    .willThrow(new DataIntegrityViolationException("uk_postit_attach_free_daily"));

            assertThatThrownBy(() -> quota.consume(author, owner))
                    .isInstanceOf(PostItDailyQuotaExceededException.class);
        }

        @Test
        @DisplayName("검증을 끄면 인연도 기록도 보지 않고 통과한다")
        void disabled_passesWithoutRecording() {
            quota = new PostItAttachQuota(postItAttachCreditRepository, relationLoader, false);

            quota.consume(author, owner);

            verifyNoInteractions(postItAttachCreditRepository, relationLoader);
        }
    }

    @Nested
    @DisplayName("사전 확인")
    class Evaluate {

        @Test
        @DisplayName("비인연·무료 사용·크레딧 없음이면 canAttach=false")
        void nothingLeft() {
            givenInyeon(false);
            givenFreeUsedToday(true);
            given(postItAttachCreditRepository.countUnconsumedPaid(author.getId(), owner.getId()))
                    .willReturn(0L);

            assertThat(quota.evaluate(author.getId(), owner.getId()))
                    .isEqualTo(new PostItAttachEligibility(false, false, 0, 0));
        }

        @Test
        @DisplayName("크레딧만 남아 있어도 canAttach=true 이고 잔여를 함께 알린다")
        void creditLeft() {
            givenInyeon(false);
            givenFreeUsedToday(true);
            given(postItAttachCreditRepository.countUnconsumedPaid(author.getId(), owner.getId()))
                    .willReturn(2L);

            assertThat(quota.evaluate(author.getId(), owner.getId()))
                    .isEqualTo(new PostItAttachEligibility(true, false, 0, 2));
        }

        @Test
        @DisplayName("인연이면 무료를 썼어도 canAttach=true")
        void inyeon() {
            givenInyeon(true);
            givenFreeUsedToday(true);
            given(postItAttachCreditRepository.countUnconsumedPaid(author.getId(), owner.getId()))
                    .willReturn(0L);

            assertThat(quota.evaluate(author.getId(), owner.getId()))
                    .isEqualTo(new PostItAttachEligibility(true, true, 0, 0));
        }

        @Test
        @DisplayName("검증을 끄면 남은 횟수와 무관하게 canAttach=true — 저장 판정과 같다")
        void disabled_alwaysAttachable() {
            quota = new PostItAttachQuota(postItAttachCreditRepository, relationLoader, false);
            givenInyeon(false);
            givenFreeUsedToday(true);
            given(postItAttachCreditRepository.countUnconsumedPaid(author.getId(), owner.getId()))
                    .willReturn(0L);

            assertThat(quota.evaluate(author.getId(), owner.getId()))
                    .isEqualTo(new PostItAttachEligibility(true, false, 0, 0));
        }
    }
}

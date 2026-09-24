package umonaz.omnibus.postit.quota;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import umonaz.omnibus.postit.domain.model.entity.PostItAttachCredit;
import umonaz.omnibus.postit.domain.projection.PostItAttachEligibility;
import umonaz.omnibus.postit.exception.PostItDailyQuotaExceededException;
import umonaz.omnibus.postit.repository.PostItAttachCreditRepository;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 포스트잇 일일 작성 한도. 비인연이 남의 문에 남기는 포스트잇은 문 주인 한 명당 KST 하루 1회 무료이고, 그 뒤로는 그 문에 산 크레딧만큼 더 쓸
 * 수 있다. 인연이면 한도가 없다.
 *
 * <p>사전 확인({@link #evaluate})과 저장 시 차감({@link #consume})이 <b>같은 클래스의 같은 규칙</b>을 탄다. 둘을 다른 곳에 두면 한쪽만
 * 고쳐져 「확인은 가능인데 저장은 막힘」이 규칙 차이로 생긴다. 남는 차이는 확인과 저장 사이에 다른 요청이 기회를 써 버리는 경우뿐이다.
 *
 * <p>쓰는 순서는 무료 → 유료다. 크레딧을 가진 사람이 그날 첫 포스트잇을 쓸 때 크레딧이 먼저 빠지면, 산 것을 공짜로 받을 수 있던 날에 쓴 셈이
 * 된다.
 *
 * <p>{@code omnibus.postit.attach-quota.enforce} 로 검증을 끌 수 있다. 서버가 먼저 배포되고 구매 API 를 모르는 앱이 남아 있는 동안,
 * 그 앱의 「추가 작성」(로컬 목업 결제)이 postIt-010 으로 막히는 것을 배포 없이 풀 자리다. 끄면 기록도 남기지 않는다.
 */
@Component
public class PostItAttachQuota {

    private final PostItAttachCreditRepository postItAttachCreditRepository;
    private final RelationLoader relationLoader;
    private final boolean enforce;

    public PostItAttachQuota(
            final PostItAttachCreditRepository postItAttachCreditRepository,
            final RelationLoader relationLoader,
            @Value("${omnibus.postit.attach-quota.enforce:true}") final boolean enforce) {
        this.postItAttachCreditRepository = postItAttachCreditRepository;
        this.relationLoader = relationLoader;
        this.enforce = enforce;
    }

    /** 지금 이 문에 남길 수 있는지. 아무것도 쓰지 않는다. */
    public PostItAttachEligibility evaluate(final UUID authorUserId, final UUID doorOwnerUserId) {
        final boolean inyeon = relationLoader.existsAcceptedBetween(authorUserId, doorOwnerUserId);
        final boolean freeAvailable = freeAvailable(authorUserId, doorOwnerUserId, today());
        final int paidCredits = countPaidCredits(authorUserId, doorOwnerUserId);

        return enforce
                ? PostItAttachEligibility.of(inyeon, freeAvailable, paidCredits)
                : PostItAttachEligibility.unrestricted(inyeon, freeAvailable, paidCredits);
    }

    /**
     * 이 문에 포스트잇 1회분을 쓴다. 무료가 남았으면 무료를, 아니면 유료 크레딧 하나를 쓰고, 둘 다 없으면 막는다.
     *
     * <p>{@code @Transactional} 을 붙이지 않는다. 기록과 차감은 포스트잇 저장과 <b>같은</b> 트랜잭션에서 끝나야 한다. 뒤이은 저장이나
     * 공개 범위 검증(postIt-005)이 실패하면 쓴 기회도 함께 되돌아간다. 호출자({@code RegisterPostItUseCase})가 이미 트랜잭션 안이다.
     *
     * <p>무료 기록은 곧바로 flush 한다. 같은 문에 두 요청이 겹치면 둘 다 「오늘 안 썼다」를 보고 무료를 기록하려 하고, 유니크 키가 뒤의 것을
     * 막는다. 이 충돌을 저장 시점까지 미루면 500 으로 나가므로, 여기서 받아 한도 초과로 돌려보낸다. 그 요청이 크레딧을 가지고 있었더라도
     * 이 트랜잭션은 이미 되돌릴 수밖에 없어 크레딧으로 넘어가지 않는다 — 다시 보내면 크레딧으로 통과한다.
     *
     * @throws PostItDailyQuotaExceededException 비인연이고 오늘 무료를 썼으며 이 문에 쓸 크레딧도 없는 경우
     */
    public void consume(final Users author, final Users doorOwner) {
        if (!enforce || relationLoader.existsAcceptedBetween(author.getId(), doorOwner.getId())) {
            return;
        }

        final ZonedDateTime now = now();
        if (freeAvailable(author.getId(), doorOwner.getId(), now.toLocalDate())) {
            useFree(author, doorOwner, now);
            return;
        }

        final List<PostItAttachCredit> oldest = postItAttachCreditRepository.lockOldestUnconsumedPaid(
                author.getId(), doorOwner.getId(), PageRequest.of(0, 1));
        if (oldest.isEmpty() || !oldest.getFirst().consume(now.toLocalDateTime())) {
            throw new PostItDailyQuotaExceededException();
        }
    }

    /** 이 문에 남은 유료 크레딧 수. */
    public int countPaidCredits(final UUID authorUserId, final UUID doorOwnerUserId) {
        return Math.toIntExact(postItAttachCreditRepository.countUnconsumedPaid(authorUserId, doorOwnerUserId));
    }

    private void useFree(final Users author, final Users doorOwner, final ZonedDateTime now) {
        try {
            postItAttachCreditRepository.saveAndFlush(PostItAttachCredit.freeUsed(author, doorOwner, now));
        } catch (final DataIntegrityViolationException alreadyUsedByConcurrentRequest) {
            throw new PostItDailyQuotaExceededException();
        }
    }

    private boolean freeAvailable(final UUID authorUserId, final UUID doorOwnerUserId, final LocalDate today) {
        return !postItAttachCreditRepository.existsByAuthorIdAndDoorOwnerIdAndFreeAttachedOn(
                authorUserId, doorOwnerUserId, today);
    }

    /** 한도의 모든 시각 기준. 무료가 KST 자정에 초기화된다. */
    private ZonedDateTime now() {
        return ZonedDateTime.now(PostItAttachCredit.QUOTA_ZONE);
    }

    private LocalDate today() {
        return now().toLocalDate();
    }
}

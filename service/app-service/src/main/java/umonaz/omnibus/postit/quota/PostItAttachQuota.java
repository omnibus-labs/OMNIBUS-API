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

    public PostItAttachEligibility evaluate(final UUID authorUserId, final UUID doorOwnerUserId) {
        final boolean inyeon = relationLoader.existsAcceptedBetween(authorUserId, doorOwnerUserId);
        final boolean freeAvailable = freeAvailable(authorUserId, doorOwnerUserId, today());
        final int paidCredits = countPaidCredits(authorUserId, doorOwnerUserId);

        return enforce
                ? PostItAttachEligibility.of(inyeon, freeAvailable, paidCredits)
                : PostItAttachEligibility.unrestricted(inyeon, freeAvailable, paidCredits);
    }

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

    private ZonedDateTime now() {
        return ZonedDateTime.now(PostItAttachCredit.QUOTA_ZONE);
    }

    private LocalDate today() {
        return now().toLocalDate();
    }
}

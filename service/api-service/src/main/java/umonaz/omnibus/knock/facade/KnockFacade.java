package umonaz.omnibus.knock.facade;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.knock.exception.KnockNotFoundException;
import umonaz.omnibus.knock.exception.PaymentAlreadyUsedException;
import umonaz.omnibus.knock.exception.SelfKnockException;
import umonaz.omnibus.knock.projection.KnockEligibility;
import umonaz.omnibus.knock.projection.KnockNotification;
import umonaz.omnibus.knock.projection.KnockResult;
import umonaz.omnibus.knock.projection.VisitAccess;
import umonaz.omnibus.knock.rdb.entity.Knock;
import umonaz.omnibus.knock.repository.KnockRepository;
import umonaz.omnibus.users.exception.UserNotFoundException;
import umonaz.omnibus.users.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class KnockFacade {

    // repository
    private final KnockRepository knockRepository;
    private final UserRepository userRepository;

    /**
     * 대상 한 명에 대한 노크 가능 여부. 문을 그릴 때와 노크 UI 를 열 때 쓴다.
     *
     * <p>사용자를 확인하지 않는다. 없는 사용자면 무료 노크 기록도 없어 「가능」이 나오지만, 실제 노크는 {@link #knock} 에서 USER-003 으로 막힌다.
     * 문 목록에 뜬 사람에게만 호출되는 조회라 매번 사용자 조회를 한 번 더 하지 않는다.
     */
    @Transactional(readOnly = true)
    public KnockEligibility checkEligibility(final UUID knockerUserId, final UUID targetUserId) {
        rejectSelfKnock(knockerUserId, targetUserId);
        return KnockEligibility.of(freeKnockAvailable(knockerUserId, targetUserId, today()));
    }

    /**
     * 노크를 보낸다. 무료·유료를 한 엔드포인트로 받는다.
     *
     * <p>{@code paymentId} 가 없으면 무료 노크다. 오늘 이미 썼으면 저장하지 않고 {@code requiresPayment} 만 돌려준다. 「무료를
     * 다 썼다」는 앱이 결제 화면으로 넘어가야 하는 정상 흐름이지 실패가 아니라, 에러 코드 대신 결과 필드로 알린다.
     *
     * <p>{@code paymentId} 가 있으면 「추가 노크 1회」 결제로 보내는 노크다. 같은 결제로 두 번 들어오면 이미 만든 노크를 그대로 돌려준다. 결제
     * 성공 뒤 응답을 못 받아 앱이 재시도하는 경우가 있어, 한 번의 결제가 두 번의 노크가 되지 않게 한다.
     */
    @Transactional
    public KnockResult knock(final UUID knockerUserId, final UUID targetUserId, final String paymentId) {
        rejectSelfKnock(knockerUserId, targetUserId);
        if (!userRepository.existsById(targetUserId)) {
            throw new UserNotFoundException();
        }

        final ZonedDateTime now = now();
        if (Objects.nonNull(paymentId)) {
            return KnockResult.of(paidKnock(knockerUserId, targetUserId, paymentId, now));
        }

        if (!freeKnockAvailable(knockerUserId, targetUserId, now.toLocalDate())) {
            return KnockResult.paymentRequired();
        }

        return KnockResult.of(knockRepository.save(Knock.free(
                userRepository.getReferenceById(knockerUserId), userRepository.getReferenceById(targetUserId), now)));
    }

    /** 문 주인이 받은 노크 목록. 응답 기한이 지났거나 차단한 상대의 노크는 빠진다. */
    @Transactional(readOnly = true)
    public List<KnockNotification> findReceivedKnocks(final UUID doorOwnerUserId) {
        return knockRepository.findReceivedKnocks(doorOwnerUserId, now().toLocalDateTime()).stream()
                .map(KnockNotification::received)
                .toList();
    }

    /** 방문자가 받은 방문 허가 목록. 방문 기한이 지난 것은 빠진다. */
    @Transactional(readOnly = true)
    public List<KnockNotification> findVisitGrants(final UUID knockerUserId) {
        return knockRepository.findVisitGrants(knockerUserId, now().toLocalDateTime()).stream()
                .map(KnockNotification::visitGranted)
                .toList();
    }

    /**
     * 문 주인이 방문을 허가한다.
     *
     * <p>권한·만료·중복 판단은 {@link Knock#grantBy} 한 곳에 있다. 목록 조회에서 만료를 걸러 내지만 목록을 받아 둔 뒤 기한이 지날 수 있어,
     * 허가 시점에 다시 본다.
     */
    @Transactional
    public KnockNotification grant(final UUID doorOwnerUserId, final UUID knockId) {
        final Knock knock = knockRepository.findWithUsersById(knockId).orElseThrow(KnockNotFoundException::new);
        knock.grantBy(doorOwnerUserId, now());
        return KnockNotification.grantIssued(knock);
    }

    /**
     * 알림을 지운다. 받은 노크와 방문 허가 모두 같은 API 로 받는다.
     *
     * <p>알림 id 가 곧 노크 id 라 어느 쪽 목록에서 지우는지는 서버가 로그인 사용자로 판별한다. 양쪽이 서로의 알림을 지울 수는 없다.
     */
    @Transactional
    public void deleteNotification(final UUID loginUserId, final UUID knockId) {
        knockRepository
                .findById(knockId)
                .orElseThrow(KnockNotFoundException::new)
                .deleteBy(loginUserId, now());
    }

    /** 이 문에 대한 방문 허가가 아직 살아 있는지와 남은 시간. */
    @Transactional(readOnly = true)
    public VisitAccess checkVisitAccess(final UUID visitorUserId, final UUID doorOwnerUserId) {
        final ZonedDateTime now = now();
        return VisitAccess.of(
                knockRepository
                        .findLatestVisitExpiresAt(visitorUserId, doorOwnerUserId, now.toLocalDateTime())
                        .orElse(null),
                now);
    }

    /**
     * 결제로 보내는 노크. 같은 결제 식별자로 이미 만든 노크가 있으면 그것을 돌려준다.
     *
     * <p>ponytail: 결제 검증 없음 — PG 연동이 없어 {@code paymentId} 를 멱등 키로만 쓴다. 결제 도메인이 생기면 저장 직전에 검증을 끼운다.
     * 그때까지 이 엔드포인트는 임의의 문자열로 추가 노크를 만들 수 있다.
     *
     * <p>다른 사람이 쓴 식별자나 다른 대상에게 쓴 식별자는 거절한다. 그대로 돌려주면 남의 노크 id 가 새어 나가고, 결제 한 건이 여러 노크로 재사용된다.
     */
    private Knock paidKnock(
            final UUID knockerUserId, final UUID targetUserId, final String paymentId, final ZonedDateTime now) {
        final Optional<Knock> alreadyPaid = knockRepository.findByPaymentId(paymentId);
        if (alreadyPaid.isPresent()) {
            final Knock knock = alreadyPaid.get();
            if (!knock.isKnocker(knockerUserId) || !knock.isDoorOwner(targetUserId)) {
                throw new PaymentAlreadyUsedException();
            }
            return knock;
        }

        return knockRepository.save(Knock.paid(
                userRepository.getReferenceById(knockerUserId),
                userRepository.getReferenceById(targetUserId),
                paymentId,
                now));
    }

    private boolean freeKnockAvailable(final UUID knockerUserId, final UUID targetUserId, final LocalDate today) {
        return !knockRepository.existsByKnockerIdAndDoorOwnerIdAndFreeKnockedOn(knockerUserId, targetUserId, today);
    }

    private void rejectSelfKnock(final UUID knockerUserId, final UUID targetUserId) {
        if (knockerUserId.equals(targetUserId)) {
            throw new SelfKnockException();
        }
    }

    /** 노크의 모든 시각 기준. 무료 1회가 KST 자정에 초기화되므로 만료 판정도 같은 기준으로 본다. */
    private ZonedDateTime now() {
        return ZonedDateTime.now(Knock.KNOCK_ZONE);
    }

    private LocalDate today() {
        return LocalDate.now(Knock.KNOCK_ZONE);
    }
}

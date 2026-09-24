package umonaz.omnibus.obituary.facade;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.obituary.exception.DuplicateObituaryContactException;
import umonaz.omnibus.obituary.exception.ObituaryContactNotFoundException;
import umonaz.omnibus.obituary.exception.ObituaryContactNotOwnedException;
import umonaz.omnibus.obituary.exception.SelfObituaryContactException;
import umonaz.omnibus.obituary.projection.ObituaryContactView;
import umonaz.omnibus.obituary.rdb.entity.ObituaryContact;
import umonaz.omnibus.obituary.repository.ObituaryContactRepository;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.UserNotFoundException;
import umonaz.omnibus.users.repository.UserRepository;

/**
 * 부고 연락처(설정 &gt; 주소록) 유스케이스.
 *
 * <p>주소록은 「마지막을 함께 나눠주었으면 하는 분」의 목록이라 항상 로그인 사용자 본인의 것만 다룬다. 모든 메서드가 소유자 ID 를 첫 인자로 받는 이유다.
 */
@Service
@RequiredArgsConstructor
public class ObituaryContactFacade {

    // repository
    private final ObituaryContactRepository obituaryContactRepository;
    private final UserRepository userRepository;

    /** 내 주소록 전체. 최근 등록 순. */
    @Transactional(readOnly = true)
    public List<ObituaryContactView> findContacts(final UUID ownerUserId) {
        return obituaryContactRepository.findAllByOwnerId(ownerUserId).stream()
                .map(ObituaryContactView::of)
                .toList();
    }

    /** 내 주소록 인원 수. */
    @Transactional(readOnly = true)
    public long countContacts(final UUID ownerUserId) {
        return obituaryContactRepository.countByOwnerUserId(ownerUserId);
    }

    /**
     * 주소록에 한 사람을 추가한다.
     *
     * <p>{@code phoneNumber} 와 {@code userCode} 는 정확히 하나만 채워져 들어온다. 둘 다 비었거나 둘 다 찬 요청, 형식이 어긋난
     * 전화번호는 요청 DTO 의 검증이 컨트롤러에 닿기 전에 400 으로 막는다. 여기서 다시 검사하면 같은 규칙이 두 곳에 남는다.
     *
     * <p>고유번호로 추가할 때 전화번호를 함께 복사해 두지 않는다. 회원의 번호는 NICE 재인증으로 바뀌고, 복사본은 그때 낡은 값이 된다. 부고를 보낼 때
     * 대상 사용자에서 다시 읽는다.
     *
     * <p>이미 있는 사람은 409 로 막는다. 차단({@code UserBlockFacade#block})처럼 조용히 넘기지 않는 것은 결과가 다르기 때문이다.
     * 차단은 「차단됨」이라는 한 가지 상태로 수렴하지만, 주소록은 같은 사람을 다른 이름으로 두 번 올릴 수 있어 사용자가 어느 쪽이 남았는지 알아야 한다.
     *
     * @param ownerUserId 로그인 사용자 ID
     * @param name 수신자 이름. 공백을 걷어낸 값
     * @param phoneNumber 비회원 연락처. 숫자만 남긴 값이거나 {@code null}
     * @param userCode 아우나 회원 고유번호이거나 {@code null}
     */
    @Transactional
    public ObituaryContactView add(
            final UUID ownerUserId, final String name, final String phoneNumber, final String userCode) {
        final Users owner = userRepository.getReferenceById(ownerUserId);

        if (Objects.isNull(userCode)) {
            if (obituaryContactRepository.existsByOwnerUserIdAndPhoneNumber(ownerUserId, phoneNumber)) {
                throw new DuplicateObituaryContactException();
            }
            return ObituaryContactView.of(
                    obituaryContactRepository.save(ObituaryContact.ofPhoneNumber(owner, name, phoneNumber)));
        }

        final Users target = userRepository.findByUserCode(userCode).orElseThrow(UserNotFoundException::new);
        if (ownerUserId.equals(target.getId())) {
            throw new SelfObituaryContactException();
        }
        if (obituaryContactRepository.existsByOwnerUserIdAndTargetUserId(ownerUserId, target.getId())) {
            throw new DuplicateObituaryContactException();
        }
        return ObituaryContactView.of(obituaryContactRepository.save(ObituaryContact.ofMember(owner, name, target)));
    }

    /**
     * 주소록에서 한 사람을 지운다.
     *
     * <p>없는 항목은 404, 남의 항목은 403 으로 구분한다. 차단 해제와 달리 조용히 성공으로 넘기지 않는 것은 삭제 대상을 ID 로 지정하기 때문이다.
     * 앱이 목록에 없는 ID 를 보냈다면 화면과 서버의 상태가 어긋난 것이고, 성공으로 덮으면 그 어긋남이 드러나지 않는다.
     *
     * <p>행을 지운다. 유니크 키가 소유자·연락처 조합을 잡고 있어, 지운 행을 남겨 두면 같은 사람을 다시 등록할 수 없다.
     */
    @Transactional
    public void delete(final UUID ownerUserId, final UUID contactId) {
        final ObituaryContact contact =
                obituaryContactRepository.findById(contactId).orElseThrow(ObituaryContactNotFoundException::new);

        if (!ownerUserId.equals(contact.getOwnerUser().getId())) {
            throw new ObituaryContactNotOwnedException();
        }

        obituaryContactRepository.delete(contact);
    }
}

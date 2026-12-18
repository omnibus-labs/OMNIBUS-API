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

@Service
@RequiredArgsConstructor
public class ObituaryContactFacade {

    // repository
    private final ObituaryContactRepository obituaryContactRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ObituaryContactView> findContacts(final UUID ownerUserId) {
        return obituaryContactRepository.findAllByOwnerId(ownerUserId).stream()
                .map(ObituaryContactView::of)
                .toList();
    }

    @Transactional(readOnly = true)
    public long countContacts(final UUID ownerUserId) {
        return obituaryContactRepository.countByOwnerUserId(ownerUserId);
    }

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

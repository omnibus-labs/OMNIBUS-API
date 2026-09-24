package umonaz.omnibus.obituary.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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

@ExtendWith(MockitoExtension.class)
@DisplayName("ObituaryContactFacade")
class ObituaryContactFacadeTest {

    @Mock
    private ObituaryContactRepository obituaryContactRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ObituaryContactFacade obituaryContactFacade;

    private final UUID ownerUserId = UUID.randomUUID();
    private final UUID targetUserId = UUID.randomUUID();
    private final UUID contactId = UUID.randomUUID();

    private Users owner() {
        return Users.builder().id(ownerUserId).name("나").build();
    }

    private Users targetUser() {
        return Users.builder()
                .id(targetUserId)
                .name("김철수")
                .userCode("EUGENE-0001")
                .build();
    }

    private void givenSaveReturnsArgument() {
        given(obituaryContactRepository.save(any(ObituaryContact.class)))
                .willAnswer(invocation -> invocation.getArgument(0));
    }

    @Nested
    @DisplayName("주소록 추가")
    class Add {

        @Test
        @DisplayName("전화번호로 추가하면 대상 사용자 없이 저장한다")
        void savesPhoneContact() {
            given(userRepository.getReferenceById(ownerUserId)).willReturn(owner());
            given(obituaryContactRepository.existsByOwnerUserIdAndPhoneNumber(ownerUserId, "01012345678"))
                    .willReturn(false);
            givenSaveReturnsArgument();

            ObituaryContactView contact = obituaryContactFacade.add(ownerUserId, "이민준", "01012345678", null);

            assertThat(contact.name()).isEqualTo("이민준");
            assertThat(contact.phoneNumber()).isEqualTo("01012345678");
            assertThat(contact.member()).isNull();
            then(userRepository).should(never()).findByUserCode(any());
        }

        @Test
        @DisplayName("고유번호로 추가하면 대상 사용자를 연결하고 전화번호는 비운다")
        void savesMemberContact() {
            given(userRepository.getReferenceById(ownerUserId)).willReturn(owner());
            given(userRepository.findByUserCode("EUGENE-0001")).willReturn(Optional.of(targetUser()));
            given(obituaryContactRepository.existsByOwnerUserIdAndTargetUserId(ownerUserId, targetUserId))
                    .willReturn(false);
            givenSaveReturnsArgument();

            ObituaryContactView contact = obituaryContactFacade.add(ownerUserId, "김철수", null, "EUGENE-0001");

            assertThat(contact.phoneNumber()).isNull();
            assertThat(contact.member().userId()).isEqualTo(targetUserId);
            assertThat(contact.member().userCode()).isEqualTo("EUGENE-0001");

            ArgumentCaptor<ObituaryContact> saved = ArgumentCaptor.forClass(ObituaryContact.class);
            then(obituaryContactRepository).should().save(saved.capture());
            assertThat(saved.getValue().getPhoneNumber()).isNull();
        }

        @Test
        @DisplayName("같은 전화번호가 이미 있으면 추가하지 않는다")
        void rejectsDuplicatePhoneNumber() {
            given(userRepository.getReferenceById(ownerUserId)).willReturn(owner());
            given(obituaryContactRepository.existsByOwnerUserIdAndPhoneNumber(ownerUserId, "01012345678"))
                    .willReturn(true);

            assertThatThrownBy(() -> obituaryContactFacade.add(ownerUserId, "이민준", "01012345678", null))
                    .isInstanceOf(DuplicateObituaryContactException.class);

            then(obituaryContactRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("같은 회원이 이미 있으면 추가하지 않는다")
        void rejectsDuplicateMember() {
            given(userRepository.getReferenceById(ownerUserId)).willReturn(owner());
            given(userRepository.findByUserCode("EUGENE-0001")).willReturn(Optional.of(targetUser()));
            given(obituaryContactRepository.existsByOwnerUserIdAndTargetUserId(ownerUserId, targetUserId))
                    .willReturn(true);

            assertThatThrownBy(() -> obituaryContactFacade.add(ownerUserId, "김철수", null, "EUGENE-0001"))
                    .isInstanceOf(DuplicateObituaryContactException.class);

            then(obituaryContactRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("없는 고유번호는 추가할 수 없다")
        void rejectsUnknownUserCode() {
            given(userRepository.getReferenceById(ownerUserId)).willReturn(owner());
            given(userRepository.findByUserCode("NOBODY-0000")).willReturn(Optional.empty());

            assertThatThrownBy(() -> obituaryContactFacade.add(ownerUserId, "김철수", null, "NOBODY-0000"))
                    .isInstanceOf(UserNotFoundException.class);

            then(obituaryContactRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("본인 고유번호는 추가할 수 없다")
        void rejectsSelfContact() {
            given(userRepository.getReferenceById(ownerUserId)).willReturn(owner());
            given(userRepository.findByUserCode("MINE-0001"))
                    .willReturn(Optional.of(Users.builder()
                            .id(ownerUserId)
                            .name("나")
                            .userCode("MINE-0001")
                            .build()));

            assertThatThrownBy(() -> obituaryContactFacade.add(ownerUserId, "나", null, "MINE-0001"))
                    .isInstanceOf(SelfObituaryContactException.class);

            then(obituaryContactRepository).should(never()).save(any());
        }
    }

    @Nested
    @DisplayName("주소록 삭제")
    class Delete {

        @Test
        @DisplayName("본인이 등록한 항목은 지운다")
        void deletesOwnContact() {
            ObituaryContact contact = ObituaryContact.ofPhoneNumber(owner(), "이민준", "01012345678");
            given(obituaryContactRepository.findById(contactId)).willReturn(Optional.of(contact));

            obituaryContactFacade.delete(ownerUserId, contactId);

            then(obituaryContactRepository).should().delete(contact);
        }

        @Test
        @DisplayName("없는 항목은 지울 수 없다")
        void rejectsUnknownContact() {
            given(obituaryContactRepository.findById(contactId)).willReturn(Optional.empty());

            assertThatThrownBy(() -> obituaryContactFacade.delete(ownerUserId, contactId))
                    .isInstanceOf(ObituaryContactNotFoundException.class);

            then(obituaryContactRepository).should(never()).delete(any());
        }

        @Test
        @DisplayName("남이 등록한 항목은 지울 수 없다")
        void rejectsOtherOwnersContact() {
            ObituaryContact contact = ObituaryContact.ofPhoneNumber(
                    Users.builder().id(UUID.randomUUID()).build(), "이민준", "01012345678");
            given(obituaryContactRepository.findById(contactId)).willReturn(Optional.of(contact));

            assertThatThrownBy(() -> obituaryContactFacade.delete(ownerUserId, contactId))
                    .isInstanceOf(ObituaryContactNotOwnedException.class);

            then(obituaryContactRepository).should(never()).delete(any());
        }
    }

    @Nested
    @DisplayName("주소록 조회")
    class Find {

        @Test
        @DisplayName("비회원 항목과 회원 항목을 구분해 내려준다")
        void mapsBothContactKinds() {
            given(obituaryContactRepository.findAllByOwnerId(ownerUserId))
                    .willReturn(List.of(
                            ObituaryContact.ofMember(owner(), "김철수", targetUser()),
                            ObituaryContact.ofPhoneNumber(owner(), "이민준", "01012345678")));

            List<ObituaryContactView> contacts = obituaryContactFacade.findContacts(ownerUserId);

            assertThat(contacts).extracting(ObituaryContactView::name).containsExactly("김철수", "이민준");
            assertThat(contacts.get(0).member().userCode()).isEqualTo("EUGENE-0001");
            assertThat(contacts.get(0).phoneNumber()).isNull();
            assertThat(contacts.get(1).member()).isNull();
            assertThat(contacts.get(1).phoneNumber()).isEqualTo("01012345678");
        }

        @Test
        @DisplayName("인원 수는 목록을 읽지 않고 센다")
        void countsWithoutLoadingList() {
            given(obituaryContactRepository.countByOwnerUserId(ownerUserId)).willReturn(28L);

            assertThat(obituaryContactFacade.countContacts(ownerUserId)).isEqualTo(28L);

            then(obituaryContactRepository).should(never()).findAllByOwnerId(any());
        }
    }
}

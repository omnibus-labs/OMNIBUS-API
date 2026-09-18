package umonaz.omnibus.door.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import umonaz.omnibus.decoration.service.DoorDecorationService;
import umonaz.omnibus.door.DoorService;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.facade.UserFacade;

@ExtendWith(MockitoExtension.class)
@DisplayName("DoorFacade — 뷰어 기준 인연 여부")
class DoorFacadeInyeonTest {

    @Mock
    private DoorDecorationService doorDecorationService;

    @Mock
    private DoorService doorService;

    @Mock
    private UserFacade userFacade;

    @Mock
    private RelationLoader relationLoader;

    @InjectMocks
    private DoorFacade doorFacade;

    private UUID viewerId;
    private UUID targetUserId;

    @BeforeEach
    void setUp() {
        viewerId = UUID.randomUUID();
        targetUserId = UUID.randomUUID();
    }

    @Nested
    @DisplayName("문 하나 조회(isInyeonWith)")
    class IsInyeonWith {

        @Test
        @DisplayName("수락 완료된 인연이면 true 다")
        void 수락된_인연이면_true() {
            given(relationLoader.existsAcceptedBetween(viewerId, targetUserId)).willReturn(true);

            assertThat(doorFacade.isInyeonWith(viewerId, targetUserId)).isTrue();
        }

        @Test
        @DisplayName("관계가 없거나 신청 대기면 false 다")
        void 인연이_아니면_false() {
            // 신청 대기(pending)는 ACCEPTED 가 아니라 조회에서 빠진다.
            given(relationLoader.existsAcceptedBetween(viewerId, targetUserId)).willReturn(false);

            assertThat(doorFacade.isInyeonWith(viewerId, targetUserId)).isFalse();
        }

        @Test
        @DisplayName("내 문을 볼 때는 조회 없이 false 다")
        void 내_문은_조회하지_않고_false() {
            assertThat(doorFacade.isInyeonWith(viewerId, viewerId)).isFalse();

            verifyNoInteractions(relationLoader);
        }
    }

    @Nested
    @DisplayName("목록 조회(findInyeonOwnerIds)")
    class FindInyeonOwnerIds {

        @Test
        @DisplayName("페이지에 실린 주인들을 한 번에 묻는다 — 문마다 묻지 않는다")
        void 페이지_주인들을_한번에_조회한다() {
            UUID otherOwnerId = UUID.randomUUID();
            Page<Door> doors = new PageImpl<>(List.of(door(targetUserId), door(otherOwnerId)));
            given(relationLoader.loadAcceptedPartnerIds(viewerId, List.of(targetUserId, otherOwnerId)))
                    .willReturn(Set.of(targetUserId));

            assertThat(doorFacade.findInyeonOwnerIds(viewerId, doors)).containsExactly(targetUserId);
        }

        @Test
        @DisplayName("주인이 없는 고아 문은 후보에서 빼고 NPE 를 내지 않는다")
        void 고아_문은_후보에서_뺀다() {
            // 고아 문 한 건 때문에 Universe 페이지 전체가 500 이 됐다(Door.getUser() 가 null).
            Door orphan = mock(Door.class);
            given(orphan.getUser()).willReturn(null);
            Page<Door> doors = new PageImpl<>(List.of(door(targetUserId), orphan));
            given(relationLoader.loadAcceptedPartnerIds(viewerId, List.of(targetUserId)))
                    .willReturn(Set.of(targetUserId));

            assertThat(doorFacade.findInyeonOwnerIds(viewerId, doors)).containsExactly(targetUserId);
        }

        @Test
        @DisplayName("빈 페이지도 빈 후보로 그대로 넘긴다")
        void 빈_페이지() {
            given(relationLoader.loadAcceptedPartnerIds(viewerId, List.of())).willReturn(Set.of());

            assertThat(doorFacade.findInyeonOwnerIds(viewerId, new PageImpl<Door>(List.of())))
                    .isEmpty();
        }

        private Door door(final UUID ownerId) {
            Users owner = mock(Users.class);
            given(owner.getId()).willReturn(ownerId);

            Door door = mock(Door.class);
            given(door.getUser()).willReturn(owner);
            return door;
        }
    }
}

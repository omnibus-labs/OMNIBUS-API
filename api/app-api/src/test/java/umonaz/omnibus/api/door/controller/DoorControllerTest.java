package umonaz.omnibus.api.door.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import umonaz.omnibus.ad.facade.DoorAdFacade;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.exception.DoorNotFoundException;
import umonaz.omnibus.door.facade.DoorFacade;
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.users.domain.model.entity.Users;

@DisplayName("DoorController — 문 응답의 인연 여부는 뷰어 기준이다")
class DoorControllerTest {

    private MockMvc mockMvc;
    private DoorFacade doorFacade;
    private DoorAdFacade doorAdFacade;

    private UUID viewerId;
    private UUID ownerId;
    private Door door;

    @BeforeEach
    void setUp() {
        doorFacade = mock(DoorFacade.class);
        doorAdFacade = mock(DoorAdFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new DoorController(doorFacade, doorAdFacade))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        viewerId = UUID.randomUUID();
        ownerId = UUID.randomUUID();
        door = door(ownerId);

        NiceAuthenticationToken auth = NiceAuthenticationToken.of(List.of(), viewerId, "token");
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);

        given(doorAdFacade.findActiveAds(any())).willReturn(List.of());
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Nested
    @DisplayName("유저 ID로 문 조회 — GET /api/door/by-user/{id}")
    class FindDoorForUser {

        @Test
        @DisplayName("이미 맺어진 인연이면 isInyeon 이 true 다")
        void 인연이면_true() throws Exception {
            given(doorFacade.findDoorForUser(ownerId.toString())).willReturn(door);
            given(doorFacade.isInyeonWith(viewerId, ownerId)).willReturn(true);

            mockMvc.perform(get("/api/door/by-user/{id}", ownerId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.isInyeon").value(true));
        }

        @Test
        @DisplayName("인연이 아니면 isInyeon 이 false 다")
        void 비인연이면_false() throws Exception {
            given(doorFacade.findDoorForUser(ownerId.toString())).willReturn(door);
            given(doorFacade.isInyeonWith(viewerId, ownerId)).willReturn(false);

            mockMvc.perform(get("/api/door/by-user/{id}", ownerId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.isInyeon").value(false));
        }

        @Test
        @DisplayName("문에 저장된 값이 아니라 로그인 사용자와 문 주인 사이의 관계로 판단한다")
        void 뷰어와_주인_기준으로_판단한다() throws Exception {
            given(doorFacade.findDoorForUser(ownerId.toString())).willReturn(door);

            mockMvc.perform(get("/api/door/by-user/{id}", ownerId)).andExpect(status().isOk());

            verify(doorFacade).isInyeonWith(viewerId, ownerId);
        }
    }

    @Nested
    @DisplayName("문 하나 조회 — GET /api/door/{doorId}")
    class FindDoor {

        @Test
        @DisplayName("주인이 없는 고아 문 id 는 500 이 아니라 없는 문과 같은 DOOR-001(400)이다")
        void 고아_문은_DOOR_001() throws Exception {
            UUID orphanDoorId = UUID.randomUUID();
            given(doorFacade.findDoor(orphanDoorId.toString())).willThrow(new DoorNotFoundException());

            mockMvc.perform(get("/api/door/{doorId}", orphanDoorId))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("DOOR-001"));
        }
    }

    @Nested
    @DisplayName("문 페이징 조회 — GET /api/door/universe")
    class FindDoors {

        @Test
        @DisplayName("뷰어와 인연인 주인의 노드만 isInyeon 이 true 다")
        void 인연인_주인만_true() throws Exception {
            UUID strangerId = UUID.randomUUID();
            Page<Door> doors = new PageImpl<>(List.of(door, door(strangerId)), PageRequest.of(0, 2), 2);

            given(doorFacade.findDoors(any())).willReturn(doors);
            given(doorFacade.findInyeonOwnerIds(viewerId, doors)).willReturn(Set.of(ownerId));

            mockMvc.perform(get("/api/door/universe")
                            .param("page", "1")
                            .param("pageSize", "2")
                            .param("sortBy", "RANDOM"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.nodes[0].isInyeon").value(true))
                    .andExpect(jsonPath("$.data.nodes[1].isInyeon").value(false));
        }

        @Test
        @DisplayName("주인이 없는 고아 문이 섞여도 500 이 아니라 200 이고, 노드에서 빠진다")
        void 고아_문이_섞여도_200() throws Exception {
            // 고아 문 한 건 때문에 PageDoorResponse 조립에서 NPE 가 나 Universe 탭 전체가 에러였다.
            Door orphan = mock(Door.class);
            given(orphan.getUser()).willReturn(null);
            Page<Door> doors = new PageImpl<>(List.of(door, orphan), PageRequest.of(0, 2), 2);
            given(doorFacade.findDoors(any())).willReturn(doors);
            given(doorFacade.findInyeonOwnerIds(viewerId, doors)).willReturn(Set.of());

            mockMvc.perform(get("/api/door/universe")
                            .param("page", "1")
                            .param("pageSize", "2")
                            .param("sortBy", "LASTED"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.nodes.length()").value(1))
                    .andExpect(jsonPath("$.data.nodes[0].userId").value(ownerId.toString()));
        }

        @Test
        @DisplayName("문마다 묻지 않고 페이지 단위로 한 번에 조회한다")
        void 페이지_단위로_한번에_조회한다() throws Exception {
            Page<Door> doors = new PageImpl<>(List.of(door, door(UUID.randomUUID())), PageRequest.of(0, 2), 2);
            given(doorFacade.findDoors(any())).willReturn(doors);
            given(doorFacade.findInyeonOwnerIds(viewerId, doors)).willReturn(Set.of());

            mockMvc.perform(get("/api/door/universe")
                            .param("page", "1")
                            .param("pageSize", "2")
                            .param("sortBy", "RANDOM"))
                    .andExpect(status().isOk());

            verify(doorFacade).findInyeonOwnerIds(viewerId, doors);
        }
    }

    private Door door(final UUID ownerId) {
        Users owner = mock(Users.class);
        given(owner.getId()).willReturn(ownerId);
        given(owner.getName()).willReturn("문주인");
        given(owner.getUserCode()).willReturn("ABC123");

        Door door = mock(Door.class);
        given(door.getId()).willReturn(UUID.randomUUID());
        given(door.getUser()).willReturn(owner);
        given(door.getEraserCount()).willReturn(3);
        return door;
    }
}

package umonaz.omnibus.api.room.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.room.facade.RoomFacade;
import umonaz.omnibus.room.projection.RoomVisitCount;
import umonaz.omnibus.room.rdb.command.RoomCommand;
import umonaz.omnibus.room.rdb.core.constant.VisitPermission;
import umonaz.omnibus.room.rdb.entity.Room;
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.users.domain.model.entity.Users;

@DisplayName("MyRoomController")
class MyRoomControllerTest {

    private MockMvc mockMvc;
    private RoomFacade roomFacade;
    private UUID loginUserId;

    @BeforeEach
    void setUp() {
        roomFacade = mock(RoomFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new MyRoomController(roomFacade))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();
        NiceAuthenticationToken auth = NiceAuthenticationToken.of(List.of(), loginUserId, "token");
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private Room roomWith(final VisitPermission visitPermission) {
        Room room = Room.builder().id(UUID.randomUUID()).build();
        room.changeVisitPermission(visitPermission);
        Users.builder().id(loginUserId).name("홍길동").userCode("A1B2C3").build().setRelationShip(room);
        return room;
    }

    @Test
    @DisplayName("조회 응답에 방문 권한이 실린다")
    void exposesVisitPermission() throws Exception {
        given(roomFacade.findMyRoomOrDefault(loginUserId)).willReturn(roomWith(VisitPermission.INYEON_ONLY));

        mockMvc.perform(get("/api/myRoom"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.visitPermission").value("INYEON_ONLY"));
    }

    @Test
    @DisplayName("이번 조회로 처음 만들어진 방은 나만 보기로 내려간다")
    void newRoomExposesPrivateOnly() throws Exception {
        Room room = Room.empty();
        Users.builder().id(loginUserId).name("홍길동").userCode("A1B2C3").build().setRelationShip(room);
        given(roomFacade.findMyRoomOrDefault(loginUserId)).willReturn(room);

        mockMvc.perform(get("/api/myRoom"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.visitPermission").value("PRIVATE_ONLY"));
    }

    @Test
    @DisplayName("방문 권한만 보낸 요청도 반영된다")
    void patchesVisitPermissionOnly() throws Exception {
        given(roomFacade.patchRoom(any(RoomCommand.class), eq(loginUserId)))
                .willReturn(roomWith(VisitPermission.PRIVATE_ONLY));

        mockMvc.perform(patch("/api/myRoom")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"visitPermission\":\"PRIVATE_ONLY\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.visitPermission").value("PRIVATE_ONLY"));

        ArgumentCaptor<RoomCommand> captor = ArgumentCaptor.forClass(RoomCommand.class);
        verify(roomFacade).patchRoom(captor.capture(), eq(loginUserId));

        RoomCommand command = captor.getValue();
        assertThat(command.visitPermission()).isEqualTo(VisitPermission.PRIVATE_ONLY);
        assertThat(command.existsVisitPermission()).isTrue();
        // 보내지 않은 꾸미기 필드는 비어 있어야 기존 값이 유지된다.
        assertThat(command.existsCurrentWall()).isFalse();
        assertThat(command.existsCurrentFloor()).isFalse();
        assertThat(command.existsCurrentProps()).isFalse();
    }

    @Test
    @DisplayName("조회 응답에 오늘·누적 조회수가 실린다")
    void exposesVisitCounts() throws Exception {
        given(roomFacade.findMyRoomOrDefault(loginUserId)).willReturn(roomWith(VisitPermission.OPEN_TO_ALL));
        given(roomFacade.countVisits(loginUserId)).willReturn(new RoomVisitCount(3L, 128L));

        mockMvc.perform(get("/api/myRoom"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.todayVisitCount").value(3))
                .andExpect(jsonPath("$.data.totalVisitCount").value(128));
    }

    @Test
    @DisplayName("방문이 없는 방도 조회수를 0 으로 내려준다")
    void exposesZeroVisitCounts() throws Exception {
        given(roomFacade.findMyRoomOrDefault(loginUserId)).willReturn(roomWith(VisitPermission.PRIVATE_ONLY));
        given(roomFacade.countVisits(loginUserId)).willReturn(new RoomVisitCount(0L, 0L));

        mockMvc.perform(get("/api/myRoom"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.todayVisitCount").value(0))
                .andExpect(jsonPath("$.data.totalVisitCount").value(0));
    }

    @Test
    @DisplayName("저장 응답에도 조회수가 실린다 — 저장 뒤 화면이 0 으로 리셋되지 않는다")
    void patchResponseKeepsVisitCounts() throws Exception {
        given(roomFacade.patchRoom(any(RoomCommand.class), eq(loginUserId)))
                .willReturn(roomWith(VisitPermission.OPEN_TO_ALL));
        given(roomFacade.countVisits(loginUserId)).willReturn(new RoomVisitCount(3L, 128L));

        mockMvc.perform(patch("/api/myRoom")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"visitPermission\":\"OPEN_TO_ALL\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.todayVisitCount").value(3))
                .andExpect(jsonPath("$.data.totalVisitCount").value(128));
    }

    @Test
    @DisplayName("정의되지 않은 방문 권한은 400 으로 막는다")
    void rejectsUnknownVisitPermission() throws Exception {
        mockMvc.perform(patch("/api/myRoom")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"visitPermission\":\"EVERYONE\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.errorCode").value("ROOM-002"));
    }
}

package umonaz.omnibus.api.door.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import umonaz.omnibus.ad.facade.DoorAdFacade;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.doodle.service.DoodleService;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.facade.DoorFacade;
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.domain.model.constant.Status;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.domain.model.vo.Position;
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 앱 기동 직후 축소된 문을 그리는 경로다. 보관한 포스트잇이 여기 섞여 오면 문을 확대해
 * {@code GET /api/postIt/by-user/{doorId}} 로 다시 맞출 때까지 문에 남아 있었다.
 */
@DisplayName("GET /api/mydoor — 문 표면 postits")
class MyDoorPostItControllerTest {

    private MockMvc mockMvc;
    private DoorFacade doorFacade;

    private UUID loginUserId;

    @BeforeEach
    void setUp() {
        doorFacade = mock(DoorFacade.class);
        DoorAdFacade doorAdFacade = mock(DoorAdFacade.class);

        mockMvc = MockMvcBuilders.standaloneSetup(
                        new MyDoorController(doorFacade, doorAdFacade, mock(DoodleService.class)))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();

        NiceAuthenticationToken auth = NiceAuthenticationToken.of(List.of(), loginUserId, "token");
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);

        given(doorAdFacade.findActiveAds(any())).willReturn(List.of());
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("보관함으로 옮긴 포스트잇은 문에 내려가지 않는다")
    void mydoor_postits_보관함_제외() throws Exception {
        PostIt onDoor = postIt(Status.ACTIVE, 0.3, 0.4);
        PostIt archived = postIt(Status.ARCHIVED, 0.8, 0.9);
        given(doorFacade.findMyDoorOrDefault(loginUserId.toString())).willReturn(door(onDoor, archived));

        mockMvc.perform(get("/api/mydoor"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.postits", Matchers.hasSize(1)))
                .andExpect(jsonPath("$.data.postits[0].id").value(onDoor.getId().toString()))
                .andExpect(jsonPath("$.data.postits[0].position.dx").value(0.3))
                .andExpect(jsonPath("$.data.postits[0].position.dy").value(0.4));
    }

    @Test
    @DisplayName("전부 보관했으면 빈 배열로 내려간다 — null 이 아니다")
    void mydoor_postits_전부_보관하면_빈배열() throws Exception {
        given(doorFacade.findMyDoorOrDefault(loginUserId.toString()))
                .willReturn(door(postIt(Status.ARCHIVED, 0.1, 0.2)));

        mockMvc.perform(get("/api/mydoor"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.postits", Matchers.hasSize(0)));
    }

    private Door door(final PostIt... postIts) {
        Users owner =
                Users.builder().id(loginUserId).name("홍길동").userCode("ABC-1234").build();

        return Door.builder()
                .id(UUID.randomUUID())
                .user(owner)
                .postits(Set.of(postIts))
                .eraserCount(3)
                .build();
    }

    private PostIt postIt(final Status status, final double dx, final double dy) {
        return PostIt.builder()
                .id(UUID.randomUUID())
                .status(status)
                .color(Color.YELLOW)
                .position(Position.builder().dx(dx).dy(dy).build())
                .build();
    }
}
